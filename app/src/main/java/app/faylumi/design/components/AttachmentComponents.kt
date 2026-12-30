package app.faylumi.design.components

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.faylumi.R
import app.faylumi.core.common.LocalizedLabels
import app.faylumi.core.files.FileStorageManager
import kotlinx.coroutines.launch

val CommonItemLocations = listOf(
    "Kitchen",
    "Bedroom",
    "Living Room",
    "Bathroom",
    "Cupboard",
    "Store Room",
    "Office",
    "Bag"
)

@Composable
fun QuickLocationChips(
    selectedLocation: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_location),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        CommonItemLocations.forEach { loc ->
            FilterChip(
                selected = selectedLocation.equals(loc, ignoreCase = true),
                onClick = { onSelect(loc) },
                label = { Text(LocalizedLabels.location(loc)) }
            )
        }
    }
}

@Composable
fun AttachmentPickerRow(
    fileStorage: FileStorageManager,
    attachmentPath: String?,
    onChanged: (String?) -> Unit,
    label: String? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val resolvedLabel = label ?: stringResource(R.string.attach_default)
    val errAdd = stringResource(R.string.attach_error_add)
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = fileStorage.copySelectedUriToPrivateStorage(uri)
                if (res.isSuccess) {
                    errorMsg = null
                    onChanged(res.getOrThrow())
                } else {
                    errorMsg = res.exceptionOrNull()?.message ?: errAdd
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (attachmentPath.isNullOrBlank()) {
            OutlinedButton(
                onClick = { picker.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_attach),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(resolvedLabel)
            }
        } else {
            AttachmentPreviewBar(
                fileStorage = fileStorage,
                attachmentPath = attachmentPath,
                onRemove = { onChanged(null) },
                onError = { errorMsg = it }
            )
            OutlinedButton(
                onClick = { picker.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.attach_replace))
            }
        }
        errorMsg?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun AttachmentPreviewBar(
    fileStorage: FileStorageManager,
    attachmentPath: String?,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    onError: ((String) -> Unit)? = null
) {
    if (attachmentPath.isNullOrBlank()) return
    val errOpen = stringResource(R.string.attach_error_open)
    var thumb by remember(attachmentPath) { mutableStateOf<Bitmap?>(null) }
    val isImg = remember(attachmentPath) { fileStorage.isImageFilename(attachmentPath) }

    LaunchedEffect(attachmentPath) {
        thumb = if (isImg) fileStorage.loadThumbnail(attachmentPath, 420) else null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            thumb?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = stringResource(R.string.attach_preview_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(if (isImg) R.drawable.ic_photo else R.drawable.ic_attach),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = fileStorage.friendlyLabel(attachmentPath),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {
                        val res = fileStorage.openAttachment(attachmentPath)
                        if (res.isFailure) {
                            onError?.invoke(res.exceptionOrNull()?.message ?: errOpen)
                        }
                    },
                    label = { Text(stringResource(R.string.action_open)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_open_file),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                if (onRemove != null) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.attach_remove))
                    }
                }
            }
        }
    }
}
