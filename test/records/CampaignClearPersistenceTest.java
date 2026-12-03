package records;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class CampaignClearPersistenceTest {
    @TempDir Path directory;

    @Test
    void anOlderProfileWithoutAClearFlagDoesNotGrantAccess() throws Exception {
        Path profile = directory.resolve("legacy.properties");
        Files.writeString(profile, """
                version=1
                record.count=1
                record.0.id=older-run
                record.0.score=25
                record.0.enemies=1
                record.0.duration=100
                record.0.completed=1
                achievement.count=0
                """);

        ProfileSnapshot snapshot = new ProfileStore(profile).load();
        assertFalse(snapshot.hasClearedCampaign());
        assertEquals("older-run", snapshot.getRecords().get(0).getRunId());
    }

    @Test
    void aClearSurvivesRestartAndLaterFailedRuns() {
        Path profile = directory.resolve("profile.properties");
        RecordsService service = new RecordsService(profile);
        try {
            assertTrue(service.completeRun(new RunRecord("first-attempt", 0, 0, 0, 1)));
            assertFalse(service.hasClearedCampaign());

            assertTrue(service.completeRun(new RunRecord("first-clear", 100, 1, 0, 2), true));
            assertTrue(service.hasClearedCampaign());
            assertTrue(service.completeRun(new RunRecord("later-attempt", 0, 0, 0, 3)));
        } finally {
            service.close();
        }
        assertNull(service.getSaveError());

        RecordsService reopened = new RecordsService(profile);
        try {
            assertTrue(reopened.hasClearedCampaign());
            assertEquals(3, reopened.getRecordCount());
        } finally {
            reopened.close();
        }
    }
}
