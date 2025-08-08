plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    id("maven-publish")
}

android {
    namespace = "org.fmm.cryptography"
    compileSdk = 36

    defaultConfig {
        minSdk = 29

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Biometric
    api(libs.androidx.biometric)
    // Jetpack Security
    api(libs.androidx.security.crypto.ktx)

    // DataStore
    api(libs.androidx.datastore.preferences)
    api(libs.androidx.datastore.core)
    api(libs.androidx.datastore.preferences.core)

    implementation(libs.javax.inject)
}

publishing{
    publications {
        create<MavenPublication>("release") {
            groupId="org.fmm.cryptography-util"
            artifactId="cryptography-util"
            version="0.0.1"

            artifact("$buildDir/outputs/aar/${project.name}-release.aar")

            pom {
                name.set("Cryptography Util library")
                description.set("Library to manage cryptography (sign, validate, encrypt, " +
                        "decrypt) operations and protect keys with biometrics")
                withXml {
                    val dependenciesNode = asNode().appendNode("dependencies")
                    configurations.api.get().dependencies.forEach {
                        if (it.group != null && it.version != null) {
                            val dependencyNode = dependenciesNode.appendNode("dependency")
                            dependencyNode.appendNode("groupId", it.group)
                            dependencyNode.appendNode("artifactId", it.name)
                            dependencyNode.appendNode("version", it.version)
                        }
                    }
                }
            }
        }
    }
}

repositories {
    maven {
        name = "mavenLocal"
        url = uri(layout.buildDirectory.dir("repo")) // Public en build/repo
        // Si quieres publicar en ~/.m2/repository (el repositorio local de Maven estándar):
        // url = uri(layout.projectDirectory.dir("../../../.m2/repository")) // Ajusta la ruta si es necesario
        // o usa System.getProperty("user.home") + "/.m2/repository"

        // Para un repositorio remoto (ej. Nexus, Artifactory, GitHub Packages):
        // url = uri("https://your.maven.repo.url/releases")
        // credentials {
        //     username = System.getenv("NEXUS_USERNAME")
        //     password = System.getenv("NEXUS_PASSWORD")
        // }
    }
}