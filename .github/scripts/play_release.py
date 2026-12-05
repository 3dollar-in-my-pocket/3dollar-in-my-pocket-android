"""release AAB 를 내부 테스트·프로덕션 트랙에 올리고 프로덕션 심사 제출까지 한 번의 edit 으로 커밋한다.

관리형 게시가 꺼져 있으면 심사 통과 즉시 출시된다.

환경 변수
- GOOGLE_PLAY_SERVICE_ACCOUNT_JSON: 서비스 계정 키(JSON 문자열)
- PACKAGE_NAME: 앱 패키지명
- AAB_PATH: 올릴 AAB 경로
- RELEASE_NAME: 릴리즈 이름 (예: v4.37.0)
- WHATS_NEW_PATH: "새로운 기능" 문구 파일 (ko-KR, 500자 이하)
- DRY_RUN: "true" 면 업로드·트랙 지정까지 하고 커밋 대신 validate 후 edit 을 버린다
- LISTING_DIR: 스토어 이미지 폴더 (기본 .github/play-store/listing). <LISTING_DIR>/ko-KR/<이미지 종류>/ 의
  PNG·JPEG 를 이름순으로 올린다. 폴더가 없거나 비어 있으면 그 종류는 스토어에 있는 그대로 둔다.
  이미지가 있으면 그 종류를 deleteall 한 뒤 upload 하고, 트랙 업데이트와 같은 edit 으로 커밋한다.

출력 (GITHUB_OUTPUT)
- version_code
- submitted: true = 심사 제출됨, false = 변경사항이 저장만 되고 콘솔에서 "검토를 위해 보내기"가 필요함
- images_uploaded: true = 스토어 이미지를 이번 edit 에 넣어 커밋함 (DRY_RUN 이면 항상 false)
"""

import json
import os
import struct
import sys

from google.oauth2 import service_account
from googleapiclient.discovery import build
from googleapiclient.errors import HttpError
from googleapiclient.http import MediaFileUpload

SCOPES = ["https://www.googleapis.com/auth/androidpublisher"]
TRACKS = ["internal", "production"]
LANGUAGE = "ko-KR"
NOTES_LIMIT = 500
DEFAULT_LISTING_DIR = ".github/play-store/listing"
IMAGE_EXTENSIONS = {".png": "image/png", ".jpg": "image/jpeg", ".jpeg": "image/jpeg"}
IMAGE_SIZE_LIMIT = 8 * 1024 * 1024
# Play Console 규격: featureGraphic 은 1024x500 한 장, phoneScreenshots 는 2~8장·변 320~3840px·긴 변 <= 짧은 변 x2
IMAGE_TYPES = {
    "featureGraphic": {"min": 1, "max": 1},
    "phoneScreenshots": {"min": 2, "max": 8},
}


def read_notes(path):
    with open(path, encoding="utf-8") as file:
        text = file.read().strip()
    if not text:
        sys.exit("새로운 기능 문구가 비어 있다.")
    if len(text) > NOTES_LIMIT:
        sys.exit(f"새로운 기능 문구가 {len(text)}자다. Play 제한은 {NOTES_LIMIT}자.")
    return text


def image_size(path):
    """PNG·JPEG 헤더에서 (가로, 세로)를 읽는다."""
    with open(path, "rb") as file:
        head = file.read(26)
        if head[:8] == b"\x89PNG\r\n\x1a\n":
            return struct.unpack(">II", head[16:24])
        if head[:2] != b"\xff\xd8":
            sys.exit(f"{path}: PNG·JPEG 가 아니다.")
        file.seek(2)
        while True:
            marker, length = struct.unpack(">2sH", file.read(4))
            if marker[0] == 0xFF and marker[1] in (0xC0, 0xC1, 0xC2):
                height, width = struct.unpack(">xHH", file.read(5))
                return width, height
            file.seek(length - 2, os.SEEK_CUR)


def check_image(image_type, path):
    if os.path.getsize(path) > IMAGE_SIZE_LIMIT:
        sys.exit(f"{path}: 8MB 를 넘는다.")
    width, height = image_size(path)
    if image_type == "featureGraphic":
        if (width, height) != (1024, 500):
            sys.exit(f"{path}: {width}x{height}. 그래픽 이미지는 1024x500 이어야 한다.")
        return
    short, long = sorted((width, height))
    if short < 320 or long > 3840 or long > short * 2:
        sys.exit(f"{path}: {width}x{height}. 스크린샷은 변 320~3840px, 긴 변 <= 짧은 변 x2 여야 한다.")


def collect_images(listing_dir):
    """올릴 이미지를 {이미지 종류: [경로…]} 로 모은다. 폴더가 없거나 비어 있는 종류는 빠진다."""
    images = {}
    for image_type, limits in IMAGE_TYPES.items():
        folder = os.path.join(listing_dir, LANGUAGE, image_type)
        if not os.path.isdir(folder):
            continue
        paths = sorted(
            os.path.join(folder, name)
            for name in os.listdir(folder)
            if os.path.splitext(name)[1].lower() in IMAGE_EXTENSIONS
        )
        if not paths:
            continue
        if not limits["min"] <= len(paths) <= limits["max"]:
            sys.exit(f"{folder}: {len(paths)}장. {image_type} 는 {limits['min']}~{limits['max']}장이어야 한다.")
        for path in paths:
            check_image(image_type, path)
        images[image_type] = paths
    return images


def upload_images(edits, package_name, edit_id, images):
    for image_type, paths in images.items():
        edits.images().deleteall(
            packageName=package_name, editId=edit_id, language=LANGUAGE, imageType=image_type
        ).execute()
        for path in paths:
            mimetype = IMAGE_EXTENSIONS[os.path.splitext(path)[1].lower()]
            edits.images().upload(
                packageName=package_name,
                editId=edit_id,
                language=LANGUAGE,
                imageType=image_type,
                media_body=MediaFileUpload(path, mimetype=mimetype),
            ).execute()
        print(f"이미지 교체: {LANGUAGE} {image_type} {len(paths)}장")


def run_edit(edits, package_name, aab_path, release_name, notes, images, dry_run, changes_not_sent_for_review):
    edit_id = edits.insert(packageName=package_name, body={}).execute()["id"]
    try:
        upload_images(edits, package_name, edit_id, images)
        media = MediaFileUpload(aab_path, mimetype="application/octet-stream", resumable=True)
        bundle = edits.bundles().upload(packageName=package_name, editId=edit_id, media_body=media).execute()
        version_code = str(bundle["versionCode"])
        print(f"업로드: versionCode {version_code}")

        release = {
            "name": release_name,
            "versionCodes": [version_code],
            "status": "completed",
            "releaseNotes": [{"language": LANGUAGE, "text": notes}],
        }
        for track in TRACKS:
            edits.tracks().update(
                packageName=package_name,
                editId=edit_id,
                track=track,
                body={"track": track, "releases": [release]},
            ).execute()
            print(f"트랙 지정: {track}")

        if dry_run:
            edits.validate(packageName=package_name, editId=edit_id).execute()
            print("DRY_RUN: validate 통과, 커밋하지 않고 edit 을 버린다.")
            edits.delete(packageName=package_name, editId=edit_id).execute()
            return version_code

        edits.commit(
            packageName=package_name,
            editId=edit_id,
            changesNotSentForReview=changes_not_sent_for_review,
        ).execute()
        return version_code
    except (HttpError, SystemExit):
        try:
            edits.delete(packageName=package_name, editId=edit_id).execute()
        except HttpError:
            pass
        raise


def write_outputs(**values):
    path = os.environ.get("GITHUB_OUTPUT")
    if not path:
        return
    with open(path, "a", encoding="utf-8") as file:
        for key, value in values.items():
            file.write(f"{key}={value}\n")


def main():
    credentials = service_account.Credentials.from_service_account_info(
        json.loads(os.environ["GOOGLE_PLAY_SERVICE_ACCOUNT_JSON"]), scopes=SCOPES
    )
    edits = build("androidpublisher", "v3", credentials=credentials, cache_discovery=False).edits()
    package_name = os.environ["PACKAGE_NAME"]
    aab_path = os.environ["AAB_PATH"]
    release_name = os.environ["RELEASE_NAME"]
    notes = read_notes(os.environ["WHATS_NEW_PATH"])
    dry_run = os.environ.get("DRY_RUN", "false").lower() == "true"
    images = collect_images(os.environ.get("LISTING_DIR") or DEFAULT_LISTING_DIR)
    if not images:
        print("스토어 이미지 없음: 이미지 업로드를 건너뛴다.")

    # 심사 거절 등으로 자동 심사 제출이 막힌 앱은 changesNotSentForReview 를 요구한다.
    # 그때는 저장만 하고 submitted=false 로 알린다. 커밋이 실패한 edit 의 업로드는 반영되지 않아 재시도해도 중복되지 않는다.
    submitted = True
    try:
        version_code = run_edit(edits, package_name, aab_path, release_name, notes, images, dry_run, False)
    except HttpError as error:
        if "changesNotSentForReview" not in str(error):
            raise
        print(f"자동 심사 제출이 막혀 저장만 한다: {error}")
        submitted = False
        version_code = run_edit(edits, package_name, aab_path, release_name, notes, images, dry_run, True)

    write_outputs(
        version_code=version_code,
        submitted=str(submitted and not dry_run).lower(),
        images_uploaded=str(bool(images) and not dry_run).lower(),
    )
    state = "DRY_RUN" if dry_run else ("심사 제출" if submitted else "저장만 됨 — 콘솔에서 검토를 위해 보내기 필요")
    image_summary = ", ".join(f"{name} {len(paths)}장" for name, paths in images.items()) or "변경 없음"
    summary = (
        f"### {release_name} ({version_code}) — {state}\n"
        f"- 트랙: {', '.join(TRACKS)}\n"
        f"- 스토어 이미지({LANGUAGE}): {image_summary}\n"
        f"- 새로운 기능:\n\n```\n{notes}\n```\n"
    )
    print(summary)
    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with open(summary_path, "a", encoding="utf-8") as file:
            file.write(summary)


if __name__ == "__main__":
    main()
