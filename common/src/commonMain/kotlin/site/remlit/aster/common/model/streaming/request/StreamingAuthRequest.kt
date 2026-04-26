package site.remlit.aster.common.model.streaming.request

import kotlinx.serialization.Serializable
import site.remlit.aster.common.model.streaming.StreamingMessage
import site.remlit.aster.common.model.streaming.StreamingMessageType
import kotlin.js.JsExport

@JsExport
@Serializable
data class StreamingAuthRequest(
    override val type: StreamingMessageType = StreamingMessageType.Auth,
    val token: String
) : StreamingMessage
