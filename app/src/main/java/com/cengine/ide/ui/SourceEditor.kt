package com.cengine.ide.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.cengine.ide.editor.TextMateSetup
import io.github.rosemoe.sora.langs.textmate.TextMateColorScheme
import io.github.rosemoe.sora.langs.textmate.TextMateLanguage
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme
import java.io.File

private class EditorHandle {
    var editor: CodeEditor? = null
}

@Composable
fun SourceEditor(file: File, onClose: (saved: Boolean) -> Unit) {
    val dark = isSystemInDarkTheme()
    val handle = remember { EditorHandle() }
    val initialText = remember(file) { runCatching { file.readText() }.getOrDefault("") }
    remember(dark) { TextMateSetup.applyTheme(dark) }

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = file.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = { onClose(false) }) { Text("Fechar") }
            Button(onClick = {
                val text = handle.editor?.text?.toString() ?: return@Button
                onClose(runCatching { file.writeText(text) }.isSuccess)
            }) { Text("Salvar") }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { context ->
                CodeEditor(context).apply {
                    colorScheme = TextMateColorScheme.create(ThemeRegistry.getInstance()).apply {
                        setColor(
                            EditorColorScheme.BLOCK_LINE,
                            android.graphics.Color.parseColor(if (dark) "#40FFFFFF" else "#30000000"),
                        )
                        setColor(
                            EditorColorScheme.BLOCK_LINE_CURRENT,
                            android.graphics.Color.parseColor(if (dark) "#8054C8FF" else "#A02196F3"),
                        )
                    }
                    setBlockLineEnabled(true)
                    setEditorLanguage(TextMateLanguage.create("text.xml", true))
                    setText(initialText)
                    handle.editor = this
                }
            },
        )
    }
}
