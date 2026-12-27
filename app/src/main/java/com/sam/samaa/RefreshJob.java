package com.sam.samaa;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import java.util.List;

public class RefreshJob extends JobService {

    public static final int JOB = 4211;

    public static void schedule(Context c) {
        JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (js == null) return;
        try {
            List<JobInfo> all = js.getAllPendingJobs();
            for (JobInfo j : all) if (j.getId() == JOB) return;
        } catch (Exception ignored) {}
        JobInfo info = new JobInfo.Builder(JOB, new ComponentName(c, RefreshJob.class))
                .setPeriodic(30L * 60 * 1000)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .build();
        try { js.schedule(info); } catch (Exception ignored) {}
    }

    @Override
    public boolean onStartJob(final JobParameters params) {
        new Thread(new Runnable() {
            public void run() {
                try { refreshAll(RefreshJob.this); } catch (Exception ignored) {}
                jobFinished(params, false);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) { return true; }

    public static void refreshAll(Context c) {
        City cur = Store.current(c);
        try {
            SeaCatalog.SeaDef sea = SeaCatalog.resolve(c, cur);
            Snapshot s = Api.load(c, cur, sea, true);
            Store.saveSnapshot(c, s);
            Alerts.notifyAll(c, s);
        } catch (Exception ignored) {}
        Widgets.updateAll(c);
    }
}
