plugins {
    id("com.android.application") version "8.7.3"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

// Numéro de version : donné par la CI (numéro d'exécution), 1 en local.
val codeVersion = (System.getenv("BANC_VERSION_CODE") ?: "1").toInt()
val racine = rootDir.resolve("../../..")

android {
    namespace = "fr.jeu4x.banc"
    compileSdk = 35
    defaultConfig {
        applicationId = "fr.jeu4x.banc"
        minSdk = 26
        targetSdk = 35
        versionCode = codeVersion
        versionName = "0.$codeVersion"
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }
    signingConfigs {
        // Clé d'essai publique du projet (app/essai/LISEZMOI.md) : jamais pour le vrai jeu.
        create("essai") {
            storeFile = racine.resolve("app/essai/cle-essai.keystore")
            storePassword = "essai-public"
            keyAlias = "essai"
            keyPassword = "essai-public"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("essai")
        }
        debug { signingConfig = signingConfigs.getByName("essai") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    // Les sprites du jeu (192 px, jour) et les modèles exportés par exporter_modeles.py.
    sourceSets["main"].assets.srcDirs(layout.buildDirectory.dir("actifs"), "actifs")
}

val copierSprites by tasks.registering(Copy::class) {
    from(racine.resolve("app/src/main/assets/sprites/jour")) { include("*.png") }
    into(layout.buildDirectory.dir("actifs/sprites"))
}
tasks.named("preBuild") { dependsOn(copierSprites) }
