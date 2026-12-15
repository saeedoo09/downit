plugins { `kotlin-dsl` }

repositories {
    // Downit: local cache repo first — this network cannot reliably
    // reach Maven Central / Google Maven from Gradle.
    maven { url = uri("/home/hatch/workspace/downit/localrepo") }
    mavenCentral()
    google()
}

dependencies {
    implementation(gradleApi())
    implementation(localGroovy())
}

kotlin { jvmToolchain(21) }
