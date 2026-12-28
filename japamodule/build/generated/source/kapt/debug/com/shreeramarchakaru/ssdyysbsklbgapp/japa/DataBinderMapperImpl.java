package com.shreeramarchakaru.ssdyysbsklbgapp.japa;

import android.util.SparseArray;
import android.util.SparseIntArray;
import android.view.View;
import androidx.databinding.DataBinderMapper;
import androidx.databinding.DataBindingComponent;
import androidx.databinding.ViewDataBinding;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogAddJapaBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogAddRemarksBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogCompletedJapaBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.DialogJapaCompletionBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentHistoryBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentJapaBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentJapaSelectionBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.FragmentSankalpBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.ItemHistoryBindingImpl;
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.databinding.ItemJapaBindingImpl;
import java.lang.IllegalArgumentException;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.RuntimeException;
import java.lang.String;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DataBinderMapperImpl extends DataBinderMapper {
  private static final int LAYOUT_DIALOGADDJAPA = 1;

  private static final int LAYOUT_DIALOGADDREMARKS = 2;

  private static final int LAYOUT_DIALOGCOMPLETEDJAPA = 3;

  private static final int LAYOUT_DIALOGJAPACOMPLETION = 4;

  private static final int LAYOUT_FRAGMENTHISTORY = 5;

  private static final int LAYOUT_FRAGMENTJAPA = 6;

  private static final int LAYOUT_FRAGMENTJAPASELECTION = 7;

  private static final int LAYOUT_FRAGMENTSANKALP = 8;

  private static final int LAYOUT_ITEMHISTORY = 9;

  private static final int LAYOUT_ITEMJAPA = 10;

  private static final SparseIntArray INTERNAL_LAYOUT_ID_LOOKUP = new SparseIntArray(10);

  static {
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_add_japa, LAYOUT_DIALOGADDJAPA);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_add_remarks, LAYOUT_DIALOGADDREMARKS);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_completed_japa, LAYOUT_DIALOGCOMPLETEDJAPA);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_japa_completion, LAYOUT_DIALOGJAPACOMPLETION);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_history, LAYOUT_FRAGMENTHISTORY);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_japa, LAYOUT_FRAGMENTJAPA);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_japa_selection, LAYOUT_FRAGMENTJAPASELECTION);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_sankalp, LAYOUT_FRAGMENTSANKALP);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.item_history, LAYOUT_ITEMHISTORY);
    INTERNAL_LAYOUT_ID_LOOKUP.put(com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.item_japa, LAYOUT_ITEMJAPA);
  }

  @Override
  public ViewDataBinding getDataBinder(DataBindingComponent component, View view, int layoutId) {
    int localizedLayoutId = INTERNAL_LAYOUT_ID_LOOKUP.get(layoutId);
    if(localizedLayoutId > 0) {
      final Object tag = view.getTag();
      if(tag == null) {
        throw new RuntimeException("view must have a tag");
      }
      switch(localizedLayoutId) {
        case  LAYOUT_DIALOGADDJAPA: {
          if ("layout/dialog_add_japa_0".equals(tag)) {
            return new DialogAddJapaBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for dialog_add_japa is invalid. Received: " + tag);
        }
        case  LAYOUT_DIALOGADDREMARKS: {
          if ("layout/dialog_add_remarks_0".equals(tag)) {
            return new DialogAddRemarksBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for dialog_add_remarks is invalid. Received: " + tag);
        }
        case  LAYOUT_DIALOGCOMPLETEDJAPA: {
          if ("layout/dialog_completed_japa_0".equals(tag)) {
            return new DialogCompletedJapaBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for dialog_completed_japa is invalid. Received: " + tag);
        }
        case  LAYOUT_DIALOGJAPACOMPLETION: {
          if ("layout/dialog_japa_completion_0".equals(tag)) {
            return new DialogJapaCompletionBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for dialog_japa_completion is invalid. Received: " + tag);
        }
        case  LAYOUT_FRAGMENTHISTORY: {
          if ("layout/fragment_history_0".equals(tag)) {
            return new FragmentHistoryBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for fragment_history is invalid. Received: " + tag);
        }
        case  LAYOUT_FRAGMENTJAPA: {
          if ("layout/fragment_japa_0".equals(tag)) {
            return new FragmentJapaBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for fragment_japa is invalid. Received: " + tag);
        }
        case  LAYOUT_FRAGMENTJAPASELECTION: {
          if ("layout/fragment_japa_selection_0".equals(tag)) {
            return new FragmentJapaSelectionBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for fragment_japa_selection is invalid. Received: " + tag);
        }
        case  LAYOUT_FRAGMENTSANKALP: {
          if ("layout/fragment_sankalp_0".equals(tag)) {
            return new FragmentSankalpBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for fragment_sankalp is invalid. Received: " + tag);
        }
        case  LAYOUT_ITEMHISTORY: {
          if ("layout/item_history_0".equals(tag)) {
            return new ItemHistoryBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for item_history is invalid. Received: " + tag);
        }
        case  LAYOUT_ITEMJAPA: {
          if ("layout/item_japa_0".equals(tag)) {
            return new ItemJapaBindingImpl(component, view);
          }
          throw new IllegalArgumentException("The tag for item_japa is invalid. Received: " + tag);
        }
      }
    }
    return null;
  }

  @Override
  public ViewDataBinding getDataBinder(DataBindingComponent component, View[] views, int layoutId) {
    if(views == null || views.length == 0) {
      return null;
    }
    int localizedLayoutId = INTERNAL_LAYOUT_ID_LOOKUP.get(layoutId);
    if(localizedLayoutId > 0) {
      final Object tag = views[0].getTag();
      if(tag == null) {
        throw new RuntimeException("view must have a tag");
      }
      switch(localizedLayoutId) {
      }
    }
    return null;
  }

  @Override
  public int getLayoutId(String tag) {
    if (tag == null) {
      return 0;
    }
    Integer tmpVal = InnerLayoutIdLookup.sKeys.get(tag);
    return tmpVal == null ? 0 : tmpVal;
  }

  @Override
  public String convertBrIdToString(int localId) {
    String tmpVal = InnerBrLookup.sKeys.get(localId);
    return tmpVal;
  }

  @Override
  public List<DataBinderMapper> collectDependencies() {
    ArrayList<DataBinderMapper> result = new ArrayList<DataBinderMapper>(1);
    result.add(new androidx.databinding.library.baseAdapters.DataBinderMapperImpl());
    return result;
  }

  private static class InnerBrLookup {
    static final SparseArray<String> sKeys = new SparseArray<String>(3);

    static {
      sKeys.put(0, "_all");
      sKeys.put(1, "japa");
      sKeys.put(2, "viewModel");
    }
  }

  private static class InnerLayoutIdLookup {
    static final HashMap<String, Integer> sKeys = new HashMap<String, Integer>(10);

    static {
      sKeys.put("layout/dialog_add_japa_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_add_japa);
      sKeys.put("layout/dialog_add_remarks_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_add_remarks);
      sKeys.put("layout/dialog_completed_japa_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_completed_japa);
      sKeys.put("layout/dialog_japa_completion_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.dialog_japa_completion);
      sKeys.put("layout/fragment_history_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_history);
      sKeys.put("layout/fragment_japa_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_japa);
      sKeys.put("layout/fragment_japa_selection_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_japa_selection);
      sKeys.put("layout/fragment_sankalp_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.fragment_sankalp);
      sKeys.put("layout/item_history_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.item_history);
      sKeys.put("layout/item_japa_0", com.shreeramarchakaru.ssdyysbsklbgapp.japa.R.layout.item_japa);
    }
  }
}
