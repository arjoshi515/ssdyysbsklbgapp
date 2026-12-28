package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection;

@kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\u0010B#\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005\u00a2\u0006\u0004\b\b\u0010\tJ\u0012\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/ui/selection/CompletedJapaDialogFragment;", "Landroidx/fragment/app/DialogFragment;", "japa", "Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/data/model/JapaItem;", "onActionSelected", "Lkotlin/Function1;", "Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/ui/selection/CompletedJapaDialogFragment$Action;", "", "<init>", "(Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/data/model/JapaItem;Lkotlin/jvm/functions/Function1;)V", "binding", "Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/databinding/DialogCompletedJapaBinding;", "onCreateDialog", "Landroid/app/Dialog;", "savedInstanceState", "Landroid/os/Bundle;", "Action", "japamodule_debug"})
public final class CompletedJapaDialogFragment extends androidx.fragment.app.DialogFragment {
    @org.jetbrains.annotations.NotNull()
    private final com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem japa = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection.CompletedJapaDialogFragment.Action, kotlin.Unit> onActionSelected = null;
    private com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogCompletedJapaBinding binding;
    
    public CompletedJapaDialogFragment(@org.jetbrains.annotations.NotNull()
    com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem japa, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection.CompletedJapaDialogFragment.Action, kotlin.Unit> onActionSelected) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public android.app.Dialog onCreateDialog(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
        return null;
    }
    
    @kotlin.Metadata(mv = {2, 2, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0006\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\t\b\u0002\u00a2\u0006\u0004\b\u0002\u0010\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/shreeramarchakaru/ssdyysbsklbgapp/japa/ui/selection/CompletedJapaDialogFragment$Action;", "", "<init>", "(Ljava/lang/String;I)V", "RESTART", "VIEW_HISTORY", "START_NEW", "japamodule_debug"})
    public static enum Action {
        /*public static final*/ RESTART /* = new RESTART() */,
        /*public static final*/ VIEW_HISTORY /* = new VIEW_HISTORY() */,
        /*public static final*/ START_NEW /* = new START_NEW() */;
        
        Action() {
        }
        
        @org.jetbrains.annotations.NotNull()
        public static kotlin.enums.EnumEntries<com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection.CompletedJapaDialogFragment.Action> getEntries() {
            return null;
        }
    }
}