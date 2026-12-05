#!/usr/bin/env python3
"""CI 유닛 테스트 결과(JUnit XML)로 PR 코멘트 본문을 만든다. 코멘트가 필요 없으면 아무것도 출력하지 않는다.

    사용: scripts/test-failure-comment.py <결과 검색 루트> <이전 코멘트 파일> <워크플로 실행 URL> <테스트 스텝 outcome>

- 모두 통과하고 직전에도 실패가 없었으면 → 출력 없음 (코멘트 안 단다. 통과 증거는 CI 체크 초록·Job Summary)
- 실패가 있으면 → "❌ N개 실패" + 실패한 테스트만 (이름 · 파일:줄 · 메시지 한두 줄)
- 직전 실패 중 이번에 통과한 게 있으면 → "✅ 다시 통과: …" (아직 실패한 건 ❌로 같이)
- 실패 목록이 직전과 같으면 → 출력 없음 (같은 코멘트를 푸시마다 반복하지 않는다. CI 체크는 빨강)

직전 실패 목록은 이 스크립트가 단 마지막 코멘트의 숨김 마커 `<!-- test-failures {"failed": [...]} -->`에서 읽는다.
<이전 코멘트 파일>은 github-actions[bot]이 단 마커 코멘트 본문을 한 줄에 하나씩 base64로 담는다(오래된 것 → 최신).

"다시 통과"는 이번 결과 XML에 통과로 찍힌 케이스만이다. Gradle 이 실패했는데(outcome != success)
직전 실패 케이스가 결과에 없으면(그 모듈 테스트가 안 돌았음) 결과를 모르므로 실패 목록에 그대로 이어 간다.
Gradle 이 성공했는데 직전 실패가 결과에 없으면 테스트가 지워졌거나 이름이 바뀐 것으로 보고 목록에서 뺀다.
결과 XML이 하나도 없거나, Gradle 이 실패했는데 실패 케이스가 없으면(컴파일 오류 등) "빌드" 가짜 케이스를 실패로 넣고
직전 실패는 그대로 이어 간다.
"""

import base64
import glob
import json
import os
import re
import sys
import xml.etree.ElementTree as ET

MARK = "<!-- test-failures "
BUILD_CASE = "빌드"
FRAME = re.compile(r"at (?P<cls>[\w.$]+)\.[\w$<>]+\((?P<file>[\w$]+\.(?:kt|java)):(?P<line>\d+)\)")


def previous_failed(path):
    """마지막 마커 코멘트의 실패 목록. 없으면 빈 목록."""
    if not os.path.exists(path):
        return []
    failed = []
    for line in open(path, encoding="utf-8"):
        line = line.strip()
        if not line:
            continue
        try:
            body = base64.b64decode(line).decode("utf-8")
        except ValueError:
            continue
        start = body.find(MARK)
        end = body.find(" -->", start)
        if start < 0 or end < 0:
            continue
        try:
            failed = list(json.loads(body[start + len(MARK):end]).get("failed", []))
        except (ValueError, AttributeError):
            continue
    return failed


def location(case_class, text):
    """스택에서 테스트 클래스(또는 그 내부 클래스·람다) 프레임의 `파일:줄`. 못 찾으면 None."""
    for match in FRAME.finditer(text or ""):
        cls = match["cls"]
        if cls == case_class or cls.startswith(case_class + "$"):
            return f'{match["file"]}:{match["line"]}'
    return None


def current_results(root):
    """({이름: passed|failed|skipped}, [(이름, 위치, 메시지)]) — 이름은 `클래스.테스트`. 결과 파일이 없으면 None."""
    files = sorted(glob.glob(os.path.join(root, "**", "build", "test-results", "**", "TEST-*.xml"), recursive=True))
    if not files:
        return None
    status, failures = {}, []
    for path in files:
        try:
            tree = ET.parse(path)
        except ET.ParseError:
            continue
        for case in tree.getroot().iter("testcase"):
            full_class = case.get("classname") or ""
            name = f'{full_class.split(".")[-1]}.{case.get("name", "")}'
            nodes = case.findall("failure") + case.findall("error")
            if nodes:
                if status.get(name) != "failed":
                    node = nodes[0]
                    text = node.text or ""
                    message = (node.get("message") or "").strip() or text.strip()
                    if len(nodes) > 1:
                        message = f"{message} (외 {len(nodes) - 1}건)"
                    failures.append((name, location(full_class, text), message))
                status[name] = "failed"
            elif name not in status:
                status[name] = "skipped" if case.find("skipped") is not None else "passed"
    return status, failures


def short(message):
    lines = [l.strip() for l in (message or "").splitlines() if l.strip()][:2]
    text = " / ".join(lines)
    return text if len(text) <= 300 else text[:297] + "…"


def comment_body(previous, results, outcome, run_url):
    """코멘트 본문. 달 필요가 없으면 None."""
    if results is None:
        return build_failed_body(previous, run_url)
    status, failures = results
    if outcome != "success" and not failures:
        return build_failed_body(previous, run_url)

    names = [name for name, _, _ in failures]
    repassed, gone, unknown = [], [], []
    for name in previous:
        if name in names:
            continue
        if name == BUILD_CASE or status.get(name) == "passed":
            repassed.append(name)
        elif outcome == "success":
            gone.append(name)
        else:
            unknown.append(name)
    if set(names + unknown) == set(previous):
        return None  # 모두 통과(둘 다 빈 목록)거나, 직전과 같은 실패

    lines = [marker(names + unknown)]
    if repassed:
        lines.append(f"### ✅ 다시 통과: {len(repassed)}개")
        lines += [f"- `{name}`" for name in repassed]
        lines.append("")
    if gone:
        lines.append(f"### ➖ 결과에서 빠짐: {len(gone)}개 (삭제·이름 변경·건너뜀)")
        lines += [f"- `{name}`" for name in gone]
        lines.append("")
    if failures:
        lines.append(f"### ❌ {len(failures)}개 실패")
        for name, where, message in failures:
            lines.append(f"- `{name}`" + (f" — `{where}`" if where else ""))
            if message:
                lines.append(f"  > {short(message)}")
        lines.append("")
    if unknown:
        lines.append(f"### ⚠️ 결과 모름: {len(unknown)}개 (직전 실패, 이번에 실행되지 않음)")
        lines += [f"- `{name}`" for name in unknown]
        lines.append("")
    lines.append(f"_[워크플로 실행]({run_url})_")
    return "\n".join(lines) + "\n"


def build_failed_body(previous, run_url):
    """빌드 실패: 테스트 결과를 모르므로 직전 실패는 목록에 그대로 이어 가고, 빌드를 실패로 더한다."""
    carried = [name for name in previous if name != BUILD_CASE]
    if BUILD_CASE in previous:
        return None  # 직전에도 빌드 실패
    lines = [marker(carried + [BUILD_CASE]), "### ❌ 빌드 실패 — 테스트를 실행하지 못함", ""]
    if carried:
        lines += [f"직전에 실패한 {len(carried)}개는 결과를 모른다 — 빌드를 고친 뒤 다시 확인한다.", ""]
    lines.append(f"_[워크플로 실행]({run_url}) 의 `testDebugUnitTest` 스텝 로그에서 오류를 확인하세요._")
    return "\n".join(lines) + "\n"


def marker(names):
    return f'{MARK}{json.dumps({"failed": names}, ensure_ascii=False)} -->'


def main():
    if len(sys.argv) != 5:
        sys.exit(__doc__)
    root, previous_path, run_url, outcome = sys.argv[1:]
    body = comment_body(previous_failed(previous_path), current_results(root), outcome, run_url)
    if body:
        sys.stdout.write(body)


if __name__ == "__main__":
    main()
