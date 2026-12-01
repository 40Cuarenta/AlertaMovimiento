package com.moviles.alertamovimiento;

import android.app.Application;
import com.moviles.alertamovimiento.di.AppContainer;

public final class AlertaMovimientoApp extends Application {

    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        appContainer = new AppContainer(this);
    }

    public AppContainer getAppContainer() {
        return appContainer;
    }
}
