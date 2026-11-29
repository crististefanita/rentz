package ro.rentzlab.app.ui.libraries;

import org.junit.*;
import ro.rentzlab.app.testing.*;
import com.google.gson.JsonParser;
import java.nio.file.*;
import java.util.zip.*;
import java.io.*;
import java.security.MessageDigest;

@AndroidComponentLayer
public final class CardUiAdoptionTest {
    @Rule public final UiAuditRule audit = new UiAuditRule();
    @Test public void scoreAndScrollableHistoryAreDeliveredByTheCommonLibrary() {
        for (String type : java.util.List.of("ScoreTableView", "ScoreHistoryView")) {
            audit.truth("Common Android score widget delivered: " + type,
                    getClass().getResource("/ro/cardtable/ui/score/" + type + ".class") != null);
        }
    }
    @Test public void pinnedArchiveAndLoadedPresentationTypesHaveTheQualifiedBytesWithoutGameOrAtfClasses() throws Exception {
        Path root = Path.of(System.getProperty("rentz.uiRepository"));
        var provenance = JsonParser.parseString(new String(Files.readAllBytes(root.resolve("provenance.json")), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        audit.equal("Adopted UI coordinate", "ro.cardtable:card-table-ui:0.3", provenance.get("coordinate").getAsString());
        audit.equal("Adopted portable core coordinate", "ro.cardtable:card-table-core:0.3", provenance.get("coreCoordinate").getAsString());
        audit.equal("Adopted Java coordinate", "ro.cardtable:card-table-names:0.1.0", provenance.get("namesCoordinate").getAsString());
        for (var file : provenance.getAsJsonArray("files")) {
            var value = file.getAsJsonObject(); audit.equal("Pinned " + value.get("path").getAsString(), value.get("sha256").getAsString(), hash(Files.readAllBytes(root.resolve(value.get("path").getAsString()))));
        }
        Path aar = root.resolve("ro/cardtable/card-table-ui/0.3/card-table-ui-0.3.aar");
        byte[] androidClasses;
        try (var zip = new ZipFile(aar.toFile())) { androidClasses = zip.getInputStream(zip.getEntry("classes.jar")).readAllBytes(); }
        byte[] portableClasses = Files.readAllBytes(root.resolve("ro/cardtable/card-table-core/0.3/card-table-core-0.3.jar"));
        verifySplitClassBytes(androidClasses, portableClasses, ro.cardtable.ui.seat.SeatContent.class, ro.cardtable.ui.seat.PlayerSeatView.class,
                ro.cardtable.ui.animation.TrickCollectionRun.class,
                ro.cardtable.ui.table.android.BoardLayout.class, ro.cardtable.ui.table.TableGeometry.class,
                ro.cardtable.ui.table.TableSeatLayout.class, ro.cardtable.ui.table.TableSizing.class,
                ro.cardtable.ui.table.PlayedCardMetrics.class, ro.cardtable.ui.table.android.PlayedCardsView.class,
                ro.cardtable.ui.table.trump.TrumpTileMetrics.class, ro.cardtable.ui.table.TableViewportPolicy.class, ro.cardtable.ui.turn.TurnPacing.class,
                ro.cardtable.ui.achievements.AchievementScreen.class, ro.cardtable.ui.achievements.AchievementNoticeView.class,
                ro.cardtable.ui.cards.CardHighlight.class, ro.cardtable.ui.cards.CardHighlightView.class,
                ro.cardtable.ui.hand.HandFan.class, ro.cardtable.ui.table.TableGeometry.VerticalBand.class,
                ro.cardtable.ui.screens.GameTitleBar.class, ro.cardtable.ui.cards.CardFaceMetrics.class,
                ro.cardtable.ui.cards.CardFaceView.class, ro.cardtable.ui.cards.CardFaceDrawable.class,
                ro.cardtable.ui.table.ScoreGridStyle.class, ro.cardtable.ui.table.PlayedCardStyle.class,
                ro.cardtable.ui.hand.HandLayoutMetrics.class, ro.cardtable.ui.theme.TableColors.class,
                ro.cardtable.ui.menu.TableMenuContent.class, ro.cardtable.ui.menu.HomeMenuContent.class,
                ro.cardtable.ui.menu.HomeMenu.class,
                ro.cardtable.ui.score.ScoreTableContent.class, ro.cardtable.ui.score.ScoreTypography.class, ro.cardtable.ui.score.HistoryContent.class,
                ro.cardtable.ui.score.HistoryGridMetrics.class, ro.cardtable.ui.score.HistoryScrollSync.class,
                ro.cardtable.ui.score.ScoreTableView.class, ro.cardtable.ui.score.ScoreHistoryView.class,
                ro.cardtable.ui.screens.GameTitleLayout.class,
                ro.cardtable.ui.seat.SeatTypography.class,
                ro.cardtable.ui.animation.TrickCollectionMotion.class);
        verifyClassBytes(Files.readAllBytes(root.resolve("ro/cardtable/card-table-names/0.1.0/card-table-names-0.1.0.jar")),
                ro.cardtable.names.PlayerNames.class);
        audit.rejects("No Whist engine on Android JVM classpath", ClassNotFoundException.class, () -> Class.forName("ro.whistlab.core.session.GameSession"));
    }
    private void verifyClassBytes(byte[] classes, Class<?>... types) throws Exception {
        verifyClassBytes(readArchiveClasses(classes, "Card Table Names"), types);
    }
    private void verifySplitClassBytes(byte[] androidClasses, byte[] portableClasses, Class<?>... types) throws Exception {
        var android = readArchiveClasses(androidClasses, "Card Table UI Android adapter");
        var portable = readArchiveClasses(portableClasses, "Card Table portable core");
        for (Class<?> type : types) {
            String marker = type.getName().replace('.', '/') + ".class";
            boolean inAndroid = android.containsKey(marker);
            boolean inPortable = portable.containsKey(marker);
            audit.truth("Marker has exactly one package owner " + marker, inAndroid ^ inPortable);
            byte[] qualified = inAndroid ? android.get(marker) : portable.get(marker);
            assertLoadedBytesMatch(marker, type, qualified);
        }
    }
    private void verifyClassBytes(java.util.Map<String, byte[]> qualified, Class<?>... types) throws Exception {
        for (Class<?> type : types) {
            String marker = type.getName().replace('.', '/') + ".class";
            audit.truth("Qualified marker present " + marker, qualified.containsKey(marker));
            assertLoadedBytesMatch(marker, type, qualified.get(marker));
        }
    }
    private java.util.Map<String, byte[]> readArchiveClasses(byte[] classes, String owner) throws Exception {
        var qualified = new java.util.HashMap<String, byte[]>();
        try (var zip = new ZipInputStream(new ByteArrayInputStream(classes))) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                audit.truth(owner + " owns only shared package namespaces " + entry.getName(), !entry.getName().startsWith("ro/whistlab/") && !entry.getName().startsWith("ro/rentzlab/") && !entry.getName().startsWith("atf/"));
                if (entry.getName().endsWith(".class")) qualified.put(entry.getName(), zip.readAllBytes());
            }
        }
        return qualified;
    }
    private void assertLoadedBytesMatch(String marker, Class<?> type, byte[] qualified) throws Exception {
        audit.truth("Qualified marker present " + marker, qualified != null);
        if (qualified == null) return;
        try (var stream = type.getClassLoader().getResourceAsStream(marker)) {
            audit.truth("Loaded marker is available " + marker, stream != null);
            if (stream != null) audit.equal("Loaded marker equals qualified binary " + marker, hash(qualified), hash(stream.readAllBytes()));
        }
    }
    private String hash(byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder();
        for (byte part : MessageDigest.getInstance("SHA-256").digest(bytes)) value.append(String.format("%02x", part & 255));
        return value.toString();
    }
}
