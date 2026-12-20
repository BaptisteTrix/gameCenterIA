pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "GameCenterIA"
include(":app")
include(":games:shared")
include(":games:undercover", ":games:complice", ":games:timesup", ":games:nuitdeloups", ":games:pokertraining", ":games:bombe", ":games:faussaire")
