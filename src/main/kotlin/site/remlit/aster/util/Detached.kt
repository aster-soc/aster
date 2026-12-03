package site.remlit.aster.util

import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

val detachedScope = CoroutineScope(Dispatchers.Default + CoroutineName("Detached"))

// todo: this likely needs to be rethought
/**
 * Launch a detached task
 *
 * @param block Code to run
 * */
inline fun detached(crossinline block: () -> Unit) =
	detachedScope.launch { block() }
