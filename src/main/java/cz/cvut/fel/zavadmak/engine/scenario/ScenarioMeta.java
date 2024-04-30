package cz.cvut.fel.zavadmak.engine.scenario;

public class ScenarioMeta {
    private String id;
    private String title;
    private String previewImagePath;
    private String progression;

    public ScenarioMeta(String id) {
        this(id, "", "");
    }

    public ScenarioMeta(String id, String title) {
        this(id, title, "");
    }

    public ScenarioMeta(String id, String title, String previewImagePath) {
        this.title = title;
        this.previewImagePath = previewImagePath;
        this.id = id;
    }

    public void setProgression(String progression) {
        this.progression = progression;
    }

    public String getProgression() {
        return progression == null ? "" : progression;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPreviewImagePath() {
        return previewImagePath;
    }

    public void setPreviewImagePath(String previewImagePath) {
        this.previewImagePath = previewImagePath;
    }
}
