package site.remlit.aster.util.sql

import org.jetbrains.exposed.v1.core.ExpressionWithColumnType
import org.jetbrains.exposed.v1.core.NotOp
import org.jetbrains.exposed.v1.core.arrayParam
import org.jetbrains.exposed.v1.core.dao.id.EntityID

/**
 * Determine if an array doesn't contain elements from another array.
 *
 * @param list Array of elements to check for
 *
 * @since 2026.5.1-SNAPSHOT
 * */
@JvmName("arrayContainsNotOpString")
infix fun <T> ExpressionWithColumnType<T>.arrayContainsNot(list: List<String>) =
	NotOp(ArrayContainsOp(this, arrayParam(list)))

/**
 * Determine if an array doesn't contain elements from another array.
 *
 * @param list Array of elements to check for
 *
 * @since 2026.5.1-SNAPSHOT
 * */
@JvmName("arrayContainsNotOpEntityIDString")
infix fun <T> ExpressionWithColumnType<T>.arrayContainsNot(list: List<EntityID<String>>) =
	NotOp(ArrayContainsOp(this, arrayParam(list.map { it.toString() })))

/**
 * Determine if an array doesn't contain elements from another array.
 *
 * @param list Array of elements to check for
 *
 * @since 2026.5.1-SNAPSHOT
 * */
@JvmName("arrayContainsNotOpInt")
infix fun <T> ExpressionWithColumnType<T>.arrayContainsNot(list: List<Int>) =
	NotOp(ArrayContainsOp(this, arrayParam(list)))
