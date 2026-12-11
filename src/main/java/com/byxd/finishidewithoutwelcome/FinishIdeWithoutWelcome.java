package com.byxd.finishidewithoutwelcome;

import com.intellij.openapi.application.Application;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.ex.ApplicationEx;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.project.ProjectManagerListener;
import com.intellij.openapi.util.SystemInfoRt;
import com.intellij.openapi.wm.ex.NoProjectStateHandler;
import com.intellij.openapi.wm.impl.welcomeScreen.WelcomeFrame;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function1;

import java.util.concurrent.atomic.AtomicReference;

public final class FinishIdeWithoutWelcome implements NoProjectStateHandler {
    private static final AtomicReference<Project> CLOSED_PROJECT = new AtomicReference<>();

    public static final class ProjectListener implements ProjectManagerListener {
        @Override
        public void projectClosed(Project project) {
            Application app = ApplicationManager.getApplication();
            if (!SystemInfoRt.isMac || app.isHeadlessEnvironment() || app.isExitInProgress()
                    || project.isDefault() || !hasNoOpenProjects()) {
                return;
            }

            // The close action asks for a Welcome handler before returning to the event queue.
            CLOSED_PROJECT.set(project);
            app.invokeLater(() -> CLOSED_PROJECT.compareAndSet(project, null), ModalityState.nonModal());
        }
    }

    @Override
    public Function1<Continuation<? super Project>, Object> createHandler() {
        if (CLOSED_PROJECT.getAndSet(null) == null || !hasNoOpenProjects()) {
            return null;
        }

        ApplicationEx app = (ApplicationEx) ApplicationManager.getApplication();
        return continuation -> {
            app.invokeLater(() -> {
                if (!app.isExitInProgress() && hasNoOpenProjects()) {
                    // Keep the IDE's save and exit checks, including prompts for unsafe background work.
                    app.exit(false, true);
                    if (!app.isDisposed() && !app.isExitInProgress() && hasNoOpenProjects()) {
                        WelcomeFrame.showNow();
                    }
                }
            }, ModalityState.nonModal());
            return null;
        };
    }

    private static boolean hasNoOpenProjects() {
        return ProjectManager.getInstance().getOpenProjects().length == 0;
    }
}
