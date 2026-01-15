public class EBook extends Book {
    private static final long serialVersionUID = 1L;
    private final String fileId;

    public EBook(int id, String title, String author, String category, double price, int stock, String fileId) {
        super(id, title, author, category, price, stock);
        this.fileId = fileId;
    }

    public String getFileId() { return fileId; }
}
