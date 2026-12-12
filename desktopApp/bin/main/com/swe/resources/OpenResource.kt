package com.swe.studyplanner.resources

import com.swe.studyplanner.model.ResourceLink
import java.awt.Desktop
import java.io.File
import java.net.URI

fun openResource(resource: ResourceLink) {
    try {
        val desktop = Desktop.getDesktop()
        if (resource.kind == "Link") {
            desktop.browse(URI(resource.location))
        } else {
            val file = File(resource.location)
            if (file.exists()) {
                desktop.open(file)
            } else {
                println("File could not be found: ${file.absolutePath}")
            }
        }
    } catch (e: Exception) {
        println("Could not open resource: ${e.message}")
    }
}
