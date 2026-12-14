package dev.riftlight.mmhelper.client.data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record Recipe(int schema, StackRef output, List<StackRef> grid) {
	public static final int SCHEMA = 1;

	// ingredient totals for list version display
	public List<StackRef> totals() {
		Map<String, StackRef> merged = new LinkedHashMap<>();
		for (StackRef stack : grid) {
			if (stack == null) continue;
			merged.merge(stack.key(), stack, (a, b) -> new StackRef(a.key(), a.name(), a.count()+b.count()));
		}
		return List.copyOf(merged.values());
	}
}
