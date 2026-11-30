package dev.roninimous.joinleavewebhook;

import java.util.Objects;

public class PayloadBuilder {

	private static final int FLAG_SUPPRESS_NOTIFICATIONS = 1 << 12;

	private String username = "";
	private String avatarUrl = "";
	private String title = "";
	private String content = "";
	private int color;
	private boolean embed;
	private boolean suppressNotifications;

	public PayloadBuilder username(String username) {
		this.username = Objects.requireNonNullElse(username, "");
		return this;
	}

	public PayloadBuilder avatarUrl(String avatarUrl) {
		this.avatarUrl = Objects.requireNonNullElse(avatarUrl, "");
		return this;
	}

	public PayloadBuilder title(String title) {
		this.title = Objects.requireNonNullElse(title, "");
		return this;
	}

	public PayloadBuilder content(String content) {
		this.content = Objects.requireNonNullElse(content, "");
		return this;
	}

	public PayloadBuilder color(int color) {
		this.color = color;
		return this;
	}

	public PayloadBuilder embed(boolean embed) {
		this.embed = embed;
		return this;
	}

	public PayloadBuilder suppressNotifications(boolean suppressNotifications) {
		this.suppressNotifications = suppressNotifications;
		return this;
	}

	public String build() {
		String jsonUsername = sanitize(username);
		String jsonAvatarUrl = sanitize(avatarUrl);
		String jsonTitle = sanitize(title);
		String jsonContent = sanitize(content);

		int flags = 0;
		if (suppressNotifications) {
			flags |= FLAG_SUPPRESS_NOTIFICATIONS;
		}

		StringBuilder sb = new StringBuilder("{");
		if (!username.isBlank()) {
			sb.append("\"username\":").append(jsonUsername).append(",");
		}
		if (!avatarUrl.isBlank()) {
			sb.append("\"avatar_url\":").append(jsonAvatarUrl).append(",");
		}
		if (flags != 0) {
			sb.append("\"flags\":").append(flags).append(",");
		}
		if (embed) {
			sb.append("\"embeds\":[{\"title\":").append(jsonTitle).append(",\"description\":").append(jsonContent).append(",\"color\":").append(color)
					.append("}]");
		} else {
			sb.append("\"content\":").append(jsonContent);
		}
		return sb.append("}").toString();
	}

	private static String sanitize(String s) {
		return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\"";
	}
}
