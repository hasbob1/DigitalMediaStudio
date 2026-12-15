import model.Asset;
import model.Edit;
import model.MediaState;
import service.EditService;

public class EditServiceTest {
    public static void main(String[] args) {
        Asset photo = new Asset("A1", "P1", Asset.AssetType.IMAGE,
                "banner.png", "assets/banner.png", "", "");
        EditService service = new EditService(clipId -> photo);
        MediaState original = service.getResult("A1");

        service.applyEdit("P1", "A1", new Edit.Rotate(90));
        service.applyEdit("P1", "A1", new Edit.Grayscale());
        MediaState edited = service.getResult("A1");
        check("Multiple decorators apply in order",
                edited.rotation() == 90 && edited.filters().contains("Grayscale"));

        check("Source is preserved", original.rotation() == 0 && original.filters().isEmpty());

        service.undo("P1");
        check("Undo removes last edit", service.getResult("A1").filters().isEmpty());

        service.redo("P1");
        check("Redo restores edit", service.getResult("A1").equals(edited));

        service.undo("P1");
        service.applyEdit("P1", "A1", new Edit.TextOverlay("Hello"));
        check("New edit clears redo", !service.redo("P1"));

        boolean rejected = false;
        try {
            service.applyEdit("P1", "A1", new Edit.Volume(50));
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        check("Invalid edit is rejected and not saved",
                rejected && service.getEditStack("A1").size() == 2);

        System.out.println("All tests passed.");
    }

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        System.out.println("PASSED: " + name);
    }
}