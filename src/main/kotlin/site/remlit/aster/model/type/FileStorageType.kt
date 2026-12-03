package site.remlit.aster.model.type

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class FileStorageType {
	@SerialName("local")
	Local
}
