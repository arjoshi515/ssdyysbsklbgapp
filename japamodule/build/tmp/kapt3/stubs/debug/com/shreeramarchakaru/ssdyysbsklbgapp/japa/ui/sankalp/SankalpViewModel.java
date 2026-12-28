package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0004\b\u0004\u0010\u0005J\u000e\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0010J\u0006\u0010\u001a\u001a\u00020\u0018J\u0006\u0010\u001b\u001a\u00020\u0018R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\n0\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0016\u0010\u000f\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00100\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0011\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00100\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000eR\u0014\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00140\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00140\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u000e\u00a8\u0006\u001c"}, d2 = {"Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/ui/sankalp/SankalpViewModel;", "Landroidx/lifecycle/AndroidViewModel;", "application", "Landroid/app/Application;", "<init>", "(Landroid/app/Application;)V", "dataSource", "Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/di/JapaFlowDataSource;", "_japa", "Landroidx/lifecycle/MutableLiveData;", "Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/data/model/JapaItem;", "japa", "Landroidx/lifecycle/LiveData;", "getJapa", "()Landroidx/lifecycle/LiveData;", "_navigateToJapa", "", "navigateToJapa", "getNavigateToJapa", "_sankalpText", "", "sankalpText", "getSankalpText", "loadJapa", "", "japaId", "onSankalpDone", "onNavigatedToJapa", "japamodule_debug"})
public final class SankalpViewModel extends androidx.lifecycle.AndroidViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaFlowDataSource dataSource = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> _japa = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> japa = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.Long> _navigateToJapa = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.LiveData<java.lang.Long> navigateToJapa = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.String> _sankalpText = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.LiveData<java.lang.String> sankalpText = null;
    
    public SankalpViewModel(@org.jetbrains.annotations.NotNull()
    android.app.Application application) {
        super(null);
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem> getJapa() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.Long> getNavigateToJapa() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.String> getSankalpText() {
        return null;
    }
    
    public final void loadJapa(long japaId) {
    }
    
    public final void onSankalpDone() {
    }
    
    public final void onNavigatedToJapa() {
    }
}