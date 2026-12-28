package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class DialogCompletedJapaBindingImpl extends DialogCompletedJapaBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = null;
    }
    // views
    @NonNull
    private final android.widget.LinearLayout mboundView0;
    @NonNull
    private final android.widget.TextView mboundView1;
    // variables
    // values
    // listeners
    // Inverse Binding Event Handlers

    public DialogCompletedJapaBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 2, sIncludes, sViewsWithIds));
    }
    private DialogCompletedJapaBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            );
        this.mboundView0 = (android.widget.LinearLayout) bindings[0];
        this.mboundView0.setTag(null);
        this.mboundView1 = (android.widget.TextView) bindings[1];
        this.mboundView1.setTag(null);
        setRootTag(root);
        // listeners
        invalidateAll();
    }

    @Override
    public void invalidateAll() {
        synchronized(this) {
                mDirtyFlags = 0x2L;
        }
        requestRebind();
    }

    @Override
    public boolean hasPendingBindings() {
        synchronized(this) {
            if (mDirtyFlags != 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean setVariable(int variableId, @Nullable Object variable)  {
        boolean variableSet = true;
        if (BR.japa == variableId) {
            setJapa((com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem) variable);
        }
        else {
            variableSet = false;
        }
            return variableSet;
    }

    public void setJapa(@Nullable com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem Japa) {
        this.mJapa = Japa;
        synchronized(this) {
            mDirtyFlags |= 0x1L;
        }
        notifyPropertyChanged(BR.japa);
        super.requestRebind();
    }

    @Override
    protected boolean onFieldChange(int localFieldId, Object object, int fieldId) {
        switch (localFieldId) {
        }
        return false;
    }

    @Override
    protected void executeBindings() {
        long dirtyFlags = 0;
        synchronized(this) {
            dirtyFlags = mDirtyFlags;
            mDirtyFlags = 0;
        }
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem japa = mJapa;
        java.lang.String javaLangStringYouHaveCompletedJapaNameJavaLangStringWithJapaCurrentCountJavaLangStringRepetitions = null;
        java.lang.String javaLangStringYouHaveCompletedJapaName = null;
        int japaCurrentCount = 0;
        java.lang.String japaName = null;
        java.lang.String javaLangStringYouHaveCompletedJapaNameJavaLangStringWithJapaCurrentCount = null;
        java.lang.String javaLangStringYouHaveCompletedJapaNameJavaLangStringWith = null;

        if ((dirtyFlags & 0x3L) != 0) {



                if (japa != null) {
                    // read japa.currentCount
                    japaCurrentCount = japa.getCurrentCount();
                    // read japa.name
                    japaName = japa.getName();
                }


                // read ("You have completed ") + (japa.name)
                javaLangStringYouHaveCompletedJapaName = ("You have completed ") + (japaName);


                // read (("You have completed ") + (japa.name)) + (" with ")
                javaLangStringYouHaveCompletedJapaNameJavaLangStringWith = (javaLangStringYouHaveCompletedJapaName) + (" with ");


                // read ((("You have completed ") + (japa.name)) + (" with ")) + (japa.currentCount)
                javaLangStringYouHaveCompletedJapaNameJavaLangStringWithJapaCurrentCount = (javaLangStringYouHaveCompletedJapaNameJavaLangStringWith) + (japaCurrentCount);


                // read (((("You have completed ") + (japa.name)) + (" with ")) + (japa.currentCount)) + (" repetitions!")
                javaLangStringYouHaveCompletedJapaNameJavaLangStringWithJapaCurrentCountJavaLangStringRepetitions = (javaLangStringYouHaveCompletedJapaNameJavaLangStringWithJapaCurrentCount) + (" repetitions!");
        }
        // batch finished
        if ((dirtyFlags & 0x3L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.mboundView1, javaLangStringYouHaveCompletedJapaNameJavaLangStringWithJapaCurrentCountJavaLangStringRepetitions);
        }
    }
    // Listener Stub Implementations
    // callback impls
    // dirty flag
    private  long mDirtyFlags = 0xffffffffffffffffL;
    /* flag mapping
        flag 0 (0x1L): japa
        flag 1 (0x2L): null
    flag mapping end*/
    //end
}