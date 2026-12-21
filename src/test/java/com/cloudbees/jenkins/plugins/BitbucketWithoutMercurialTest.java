package com.cloudbees.jenkins.plugins;

import hudson.model.FreeStyleProject;
import hudson.plugins.git.GitSCM;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.RealJenkinsExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class BitbucketWithoutMercurialTest {

    @RegisterExtension
    private static final RealJenkinsExtension REAL_JENKINS = new RealJenkinsExtension()
            .omitPlugins("mercurial")
            .withTimeout(120);

    @Test
    void webhooksWorkWithoutMercurial() throws Throwable {
        REAL_JENKINS.then(BitbucketWithoutMercurialTest::verifyWebhooks);
    }

    private static void verifyWebhooks(JenkinsRule j) throws Exception {
        assertNull(j.jenkins.getPlugin("mercurial"));
        assertNotNull(j.jenkins.getPlugin("bitbucket"));

        FreeStyleProject project = j.createFreeStyleProject();
        project.setScm(new GitSCM("https://bitbucket.org/test/repo"));
        BitBucketTrigger trigger = new BitBucketTrigger();
        project.addTrigger(trigger);
        trigger.start(project, true);

        // compare by name: the enum is package-private and lives in the plugin class loader here
        BitbucketJobProbe probe = new BitbucketJobProbe();
        Object git = probe.triggerMatchingJobs("user", "https://bitbucket.org/test/repo", "git", "{}");
        Object hg = probe.triggerMatchingJobs("user", "https://bitbucket.org/test/other", "hg", "{}");
        assertEquals("TRIGGERED", git.toString());
        assertEquals("NO_MATCH", hg.toString());
    }
}
