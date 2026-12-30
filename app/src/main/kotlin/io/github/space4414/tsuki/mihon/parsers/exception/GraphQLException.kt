package io.github.space4414.tsuki.mihon.parsers.exception

import io.github.space4414.tsuki.mihon.parsers.InternalParsersApi
import io.github.space4414.tsuki.mihon.parsers.util.json.mapJSONNotNull
import okio.IOException
import org.json.JSONArray

public class GraphQLException @InternalParsersApi constructor(errors: JSONArray) : IOException() {

	public val messages: List<String> = errors.mapJSONNotNull {
		it.getString("message")
	}

	override val message: String
		get() = messages.joinToString("\n")
}

