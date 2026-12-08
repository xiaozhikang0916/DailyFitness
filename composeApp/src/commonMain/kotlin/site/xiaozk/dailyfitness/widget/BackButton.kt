package site.xiaozk.dailyfitness.widget

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import org.jetbrains.compose.resources.stringResource
import site.xiaozk.dailyfitness.resources.*

/**
 * @author: xiaozhikang
 * @mail: xiaozhikang0916@gmail.com
 * @create: 2023/3/3
 */

@Composable
fun BackButton(icon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft, onBackClick: () -> Unit = {}) {
    IconButton(onClick = onBackClick) {
        Icon(painter = rememberVectorPainter(image = icon), contentDescription = stringResource(Res.string.top_action_back))
    }
}
