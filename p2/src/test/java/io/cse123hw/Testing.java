package io.cse123hw;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class Testing {
    private LinkedRepository repo1;
    private LinkedRepository repo2;

    // Occurs before each of the individual test cases
    // (creates new repos and resets commit ids)
    @BeforeEach
    public void setUp() {
        repo1 = new LinkedRepository("repo1");
        repo2 = new LinkedRepository("repo2");
        LinkedRepository.Commit.resetIds();
    }

    @Test
    @DisplayName("LinkedRepository GetRepoSize Test")
    public void linkedRepositoryGetRepoSizeTest() {
        for (int i = 0; i < 60; i++) {
            repo1.commit(String.valueOf(i));
            assertEquals(i + 1, repo1.getRepoSize());
        }
        for (int i = 59; i >= 0; i--) {
            repo1.drop(String.valueOf(i));
            assertEquals(i, repo1.getRepoSize());
        }
    }

    @Test
    @DisplayName("LinkedRepository Invalid Commit Msg")
    public void linkedRepositoryInvalidCommit() {
        assertThrows(IllegalArgumentException.class, () -> {
            repo1.commit(null);
        });
    }

    @Test
    @DisplayName("LinkedRepository GetRepoHead Test")
    public void linkedRepositoryGetRepoHeadTest() {
        assertEquals(null, repo1.getRepoHead());
        repo1.commit("commit0");
        assertEquals("0", repo1.getRepoHead());
    }

    @Test
    @DisplayName("LinkedRepository Contains Test")
    public void linkedRepositoryContainsTest() {
        assertFalse(repo1.contains("0"));
        assertThrows(IllegalArgumentException.class, () -> {
            repo1.contains(null);
        });
        repo1.commit("commit0");
        assertTrue(repo1.contains("0"));
    }

    @Test
    @DisplayName("LinkedRepository Drop on Empty")
    public void linkedRepositoryDropOnEmpty() throws InterruptedException {
        assertFalse(repo1.drop("0"));
    }

    @Test
    @DisplayName("LinkedRepository Drop head")
    public void linkedRepositoryDropHead() throws InterruptedException {
        commitAll(repo1, new String[]{ "0", "1", "2" });
        assertTrue(repo1.drop("0"));
    }

    @Test
    @DisplayName("LinkedRepository Drop end")
    public void linkedRepositoryDropEnd() throws InterruptedException {
        commitAll(repo1, new String[]{ "0", "1", "2" });
        assertTrue(repo1.drop("2"));
    }

    @Test
    @DisplayName("LinkedRepository Drop middle")
    public void linkedRepositoryDropMiddle() throws InterruptedException {
        commitAll(repo1, new String[]{ "0", "1", "2" });
        assertTrue(repo1.drop("1"));
    }

    @Test
    @DisplayName("LinkedRepository Synchronize Front Case")
    public void linkedRepositorySynchronizeFrontCase() throws InterruptedException {
        // repo1 newer commits, repo2 older commits
        commitAll(repo1, new String[]{"newer1", "newer2"});
        commitAll(repo2, new String[]{"older1", "older2"});
        
        int initialRepo1Size = repo1.getRepoSize();
        int initialRepo2Size = repo2.getRepoSize();
        
        repo1.synchronize(repo2);
        
        assertEquals(initialRepo1Size + initialRepo2Size, repo1.getRepoSize());
        assertEquals(0, repo2.getRepoSize());
        assertEquals(null, repo2.getRepoHead());
        
        // chronological order
        testHistory(repo1, 4, new String[]{"newer1", "newer2", "older1", "older2"});
    }

    @Test
    @DisplayName("LinkedRepository Synchronize Middle Case")
    public void linkedRepositorySynchronizeMiddleCase() throws InterruptedException {
        commitAll(repo1, new String[]{"first"});
        commitAll(repo2, new String[]{"middle1", "middle2"});
        commitAll(repo1, new String[]{"last"});
        
        int initialRepo1Size = repo1.getRepoSize();
        int initialRepo2Size = repo2.getRepoSize();
        
        repo1.synchronize(repo2);

        assertEquals(initialRepo1Size + initialRepo2Size, repo1.getRepoSize());
        assertEquals(0, repo2.getRepoSize());
        assertEquals(null, repo2.getRepoHead());
        
        testHistory(repo1, 4, new String[]{"first", "middle1", "middle2", "last"});
    }

    @Test
    @DisplayName("LinkedRepository Synchronize Empty Case")
    public void linkedRepositorySynchronizeEmptyCase() throws InterruptedException {  
        // Case 1: This repo empty, other repo has commits
        commitAll(repo2, new String[]{"commit1", "commit2"});
        int repo2Size = repo2.getRepoSize();
        
        repo1.synchronize(repo2);
        
        assertEquals(repo2Size, repo1.getRepoSize());
        assertEquals(0, repo2.getRepoSize());
        assertEquals(null, repo2.getRepoHead());
        testHistory(repo1, 2, new String[]{"commit1", "commit2"});
        
        setUp();

        // Case 2: Other repo empty, this repo has commits
        commitAll(repo1, new String[]{"commit3", "commit4"});
        int repo1Size = repo1.getRepoSize();
        String originalHead = repo1.getRepoHead();
        
        repo1.synchronize(repo2);
        
        assertEquals(repo1Size, repo1.getRepoSize());
        assertEquals(0, repo2.getRepoSize());
        assertEquals(null, repo2.getRepoHead());
        assertEquals(originalHead, repo1.getRepoHead());
    }

    @Test
    @DisplayName("LinkedRepository Synchronize End Case")
    public void linkedRepositorySynchronizeEndCase() throws InterruptedException {
        // repo2 has newer commits, repo1 has older commits
        commitAll(repo2, new String[]{"older1", "older2"});
        commitAll(repo1, new String[]{"newer1", "newer2"});
        
        int initialRepo1Size = repo1.getRepoSize();
        int initialRepo2Size = repo2.getRepoSize();
        
        repo1.synchronize(repo2);

        assertEquals(initialRepo1Size + initialRepo2Size, repo1.getRepoSize());
        assertEquals(0, repo2.getRepoSize());
        assertEquals(null, repo2.getRepoHead());
        
        // chronological order
        testHistory(repo1, 4, new String[]{"older1", "older2", "newer1", "newer2"});
    }

    /////////////////////////////////////////////////////////////////////////////////
    // PROVIDED HELPER METHODS (You don't have to use these if you don't want to!) //
    /////////////////////////////////////////////////////////////////////////////////

    // Commits all of the provided messages into the provided repo, making sure timestamps
    // are correctly sequential (no ties). If used, make sure to include
    //      'throws InterruptedException'
    // much like we do with 'throws FileNotFoundException'. 
    // repo and messages should be non-null.
    // Example useage:
    //
    // repo1:
    //      head -> null
    // To commit the messages "one", "two", "three", "four"
    //      commitAll(repo1, new String[]{"one", "two", "three", "four"})
    // This results in the following after picture
    // repo1:
    //      head -> "four" -> "three" -> "two" -> "one" -> null
    //
    // YOU DO NOT NEED TO UNDERSTAND HOW THIS METHOD WORKS TO USE IT! (this is why documentation
    // is important!)
    public void commitAll(LinkedRepository repo, String[] messages) throws InterruptedException {
        // Commit all of the provided messages
        for (String message : messages) {
            int size = repo.getRepoSize();
            repo.commit(message);
            
            // Make sure exactly one commit was added to the repo
            assertEquals(size + 1, repo.getRepoSize(),
                         String.format("Size not correctly updated after commiting message [%s]",
                                       message));

            // Sleep to guarantee that all commits have different time stamps
            Thread.sleep(2);
        }
    }

    // Makes sure the given repositories history is correct up to 'n' commits, checking against
    // all commits made in order. repo and allCommits should be non-null.
    // Example useage:
    //
    // repo1:
    //      head -> "four" -> "three" -> "two" -> "one" -> null
    //      (Commits made in the order ["one", "two", "three", "four"])
    // To test the getHistory() method up to n=3 commits this can be done with:
    //      testHistory(repo1, 3, new String[]{"one", "two", "three", "four"})
    // Similarly, to test getHistory() up to n=4 commits you'd use:
    //      testHistory(repo1, 4, new String[]{"one", "two", "three", "four"})
    //
    // YOU DO NOT NEED TO UNDERSTAND HOW THIS METHOD WORKS TO USE IT! (this is why documentation
    // is important!)
    public void testHistory(LinkedRepository repo, int n, String[] allCommits) {
        int totalCommits = repo.getRepoSize();
        assertTrue(n <= totalCommits,
                   String.format("Provided n [%d] too big. Only [%d] commits",
                                 n, totalCommits));
        
        String[] nCommits = repo.getHistory(n).split("\n");
        
        assertTrue(nCommits.length <= n,
                   String.format("getHistory(n) returned more than n [%d] commits", n));
        assertTrue(nCommits.length <= allCommits.length,
                   String.format("Not enough expected commits to check against. " +
                                 "Expected at least [%d]. Actual [%d]",
                                 n, allCommits.length));
        
        for (int i = 0; i < n; i++) {
            String commit = nCommits[i];

            // Old commit messages/ids are on the left and the more recent commit messages/ids are
            // on the right so need to traverse from right to left
            int backwardsIndex = totalCommits - 1 - i;
            String commitMessage = allCommits[backwardsIndex];

            assertTrue(commit.contains(commitMessage),
                       String.format("Commit [%s] doesn't contain expected message [%s]",
                                     commit, commitMessage));
            assertTrue(commit.contains("" + backwardsIndex),
                       String.format("Commit [%s] doesn't contain expected id [%d]",
                                     commit, backwardsIndex));
        }
    }
}
