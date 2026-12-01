package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV

val grantStoragePermissionsPatch = patch(
    name = "Grant storage permissions",
    description = "Adds external storage permissions to the manifest so the tuner service can detect recording storage. Experimental: the app declares no storage permission and its SD mount check is stubbed, so this alone may not make recording work. The added permissions still have to be granted in Android settings.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val declared = root.children("uses-permission").map { element ->
                element.attribute("android:name")
            }
            listOf(
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE"
            ).filter { it !in declared }.forEach { permission ->
                root.appendChild("uses-permission") { element ->
                    element.setAttribute("android:name", permission)
                }
            }
        }
    }
}
