package site.remlit.aster.model.type

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Federation Policy types determine how a Policy should be enforced
 * */
@Serializable
enum class PolicyType {
	/**
	 * No communication allowed either direction.
	 * */
	@SerialName("block")
	Block,

	/**
	 * Quietly ignore remote host. Targeted activities (follows, likes) will be ignored
	 * but notes can still be received.
	 * */
	@SerialName("silence")
	Silence,

	/**
	 * Append content warnings (`cw`) on incoming note.
	 * */
	@SerialName("forceContentWarning")
	ForceContentWarning,

	/**
	 * Append sensitive tag on new user.
	 * */
	@SerialName("forceSensitive")
	ForceSensitive
}
