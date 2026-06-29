package fs.cty.aphrodite.core.shell

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import fs.cty.aphrodite.core.utils.FABConfig

@Stable
class FABController {
    var config by mutableStateOf<FABConfig?>(null)

    fun show(config: FABConfig) {
        this.config = config
    }

    fun hide() {
        config = null
    }
}