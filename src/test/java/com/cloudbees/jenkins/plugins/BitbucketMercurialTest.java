package com.cloudbees.jenkins.plugins;

import hudson.model.FreeStyleProject;
import hudson.plugins.mercurial.MercurialSCM;
import hudson.plugins.mercurial.MercurialSCMSource;
import jenkins.branch.BranchSource;
import org.jenkinsci.plugins.workflow.multibranch.WorkflowMultiBranchProject;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

import static org.junit.jupiter.api.Assertions.assertEquals;

@WithJenkins
class BitbucketMercurialTest {

    private static final String REPO = "https://bitbucket.org/test/repo";

    @Test
    void matchesMercurialJob(JenkinsRule j) throws Exception {
        FreeStyleProject project = j.createFreeStyleProject();
        project.setScm(new MercurialSCM(REPO));
        BitBucketTrigger trigger = new BitBucketTrigger();
        project.addTrigger(trigger);
        trigger.start(project, true);

        assertEquals(BitbucketWebhookResult.TRIGGERED,
                new BitbucketJobProbe().triggerMatchingJobs("user", REPO, "hg", "{}"));
        assertEquals(BitbucketWebhookResult.NO_MATCH,
                new BitbucketJobProbe().triggerMatchingJobs("user", "https://bitbucket.org/test/other", "hg", "{}"));
    }

    @Test
    void matchesMercurialMultibranch(JenkinsRule j) throws Exception {
        WorkflowMultiBranchProject project = j.jenkins.createProject(WorkflowMultiBranchProject.class, "mbp");
        project.getSourcesList().add(new BranchSource(new MercurialSCMSource(REPO)));

        assertEquals(BitbucketWebhookResult.TRIGGERED,
                new BitbucketJobProbe().triggerMatchingJobs("user", REPO, "hg", "{}"));
        j.waitUntilNoActivity();
    }
}
