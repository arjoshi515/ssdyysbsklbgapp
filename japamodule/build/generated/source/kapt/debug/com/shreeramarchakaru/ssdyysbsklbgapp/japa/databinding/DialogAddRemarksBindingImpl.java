package com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.BR;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.View;
@SuppressWarnings("unchecked")
public class DialogAddRemarksBindingImpl extends DialogAddRemarksBinding  {

    @Nullable
    private static final androidx.databinding.ViewDataBinding.IncludedLayouts sIncludes;
    @Nullable
    private static final android.util.SparseIntArray sViewsWithIds;
    static {
        sIncludes = null;
        sViewsWithIds = new android.util.SparseIntArray();
        sViewsWithIds.put(R.id.etRemarks, 2);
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

    public DialogAddRemarksBindingImpl(@Nullable androidx.databinding.DataBindingComponent bindingComponent, @NonNull View root) {
        this(bindingComponent, root, mapBindings(bindingComponent, root, 3, sIncludes, sViewsWithIds));
    }
    private DialogAddRemarksBindingImpl(androidx.databinding.DataBindingComponent bindingComponent, View root, Object[] bindings) {
        super(bindingComponent, root, 0
            , (com.google.android.material.textfield.TextInputEditText) bindings[2]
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
        java.lang.String javaLangStringTotalCountJapaCurrentCountJavaLangStringJapaTargetCount = null;
        java.lang.String javaLangStringTotalCountJapaCurrentCountJavaLangString = null;
        com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem japa = mJapa;
        java.lang.String javaLangStringTotalCountJapaCurrentCount = null;
        int japaCurrentCount = 0;
        int japaTargetCount = 0;

        if ((dirtyFlags & 0x3L) != 0) {



                if (japa != null) {
                    // read japa.currentCount
                    japaCurrentCount = japa.getCurrentCount();
                    // read japa.targetCount
                    japaTargetCount = japa.getTargetCount();
                }


                // read ("Total Count: ") + (japa.currentCount)
                javaLangStringTotalCountJapaCurrentCount = ("Total Count: ") + (japaCurrentCount);


                // read (("Total Count: ") + (japa.currentCount)) + (" / ")
                javaLangStringTotalCountJapaCurrentCountJavaLangString = (javaLangStringTotalCountJapaCurrentCount) + (" / ");


                // read ((("Total Count: ") + (japa.currentCount)) + (" / ")) + (japa.targetCount)
                javaLangStringTotalCountJapaCurrentCountJavaLangStringJapaTargetCount = (javaLangStringTotalCountJapaCurrentCountJavaLangString) + (japaTargetCount);
        }
        // batch finished
        if ((dirtyFlags & 0x3L) != 0) {
            // api target 1

            androidx.databinding.adapters.TextViewBindingAdapter.setText(this.mboundView1, javaLangStringTotalCountJapaCurrentCountJavaLangStringJapaTargetCount);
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