package fs.cty.aphrodite.core.utils

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

@Immutable
data class FABConfig(
    val onClick: () -> Unit,
    @param:DrawableRes val icon: Int,
    @param:StringRes val contentDescription: Int
)
