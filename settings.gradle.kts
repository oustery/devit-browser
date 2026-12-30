pluginManagement {
    // Tencent/Huawei mirror Central ahead of repo1.maven.org: shared CI IPs can hit the
    // Central per-IP rate limit (HTTP 429) which makes plugin resolution non-deterministic.
    repositories {
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { maven("https://maven.aliyun.com/repository/public"); maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/"); google(); mavenCentral() }
}
rootProject.name = "DevSurf"
include(":app", ":ad-filter")
