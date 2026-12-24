import io.github.keiyoushi.gradle.api.ContentWarning

plugins {
    alias(kei.plugins.extension)
}

keiyoushi {
    name = "Manga Ball ITA"
    pkgName = "it.mangaballita"
    versionCode = 1
    contentWarning = ContentWarning.MIXED

    source {
        lang = "it"
        baseUrl = "https://mangaball.net"
    }

    deeplink {
        host("mangaball.com")
        host("mangaball.net")
        path("/title-detail/..*")
        path("/chapter-detail/..*")
    }
}
