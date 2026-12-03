package com.antdm.showcase.demos

import androidx.compose.runtime.Composable
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

@Composable
internal actual fun rememberShowcasePhotoPicker(
    multiple: Boolean,
    onPicked: (List<ShowcasePhoto>) -> Unit,
): () -> Unit = {
    val picker = JFileChooser().apply {
        isMultiSelectionEnabled = multiple
        fileFilter = FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif", "webp", "bmp")
    }
    if (picker.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
        val files = if (multiple) picker.selectedFiles.toList() else listOfNotNull(picker.selectedFile)
        onPicked(files.map { ShowcasePhoto(it.toURI().toString(), it.length()) })
    }
}
