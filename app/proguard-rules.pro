-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

-keep class com.kakao.sdk.**.model.* { <fields>; }
-keep class * extends com.google.gson.TypeAdapter

-keep class com.threedollar.network.data.** { *; }
-keep class com.threedollar.network.request.** { *; }
-keep class com.threedollar.common.base.BaseResponse { *; }
-keep class com.threedollar.common.sdui.model.** { *; }
-keep class com.zion830.threedollars.datasource.model.** { *; }
-keepclassmembers class com.threedollar.domain.login.model.FeedbackTypeModel { <fields>; }

-keepnames class * extends androidx.fragment.app.Fragment
