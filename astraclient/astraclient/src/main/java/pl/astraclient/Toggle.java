package pl.astraclient;

public class Toggle {
	public final String id;
	public final String name;
	public boolean enabled;
	public final boolean defaultEnabled;

	public Toggle(String id, String name, boolean enabled) {
		this.id = id;
		this.name = name;
		this.enabled = enabled;
		this.defaultEnabled = enabled;
	}
}
