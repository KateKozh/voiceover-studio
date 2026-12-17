package studio.model;

/** Статусы реплики: от новой до принятой заказчиком. */
public enum LineStatus {
    NEW("новая"),
    RECORDED("записана"),
    PROCESSED("обработана"),
    ACCEPTED("принята"),
    REVISION("на правке");

    private final String title;

    LineStatus(String title) { this.title = title; }

    public String getTitle() { return title; }
}
