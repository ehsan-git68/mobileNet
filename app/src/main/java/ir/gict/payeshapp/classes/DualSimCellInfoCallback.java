//package ir.gict.payeshapp.classes;
//
//import android.content.Context;
//import android.telephony.CellInfo;
//import android.telephony.CellInfoCallback;
//import android.telephony.CellInfoGsm;
//import android.telephony.CellInfoLte;
//import android.telephony.CellInfoWcdma;
//import android.telephony.SubscriptionManager;
//import android.telephony.TelephonyManager;
//
//import java.util.List;
//
//public class DualSimCellInfoCallback() extends CellInfoCallback {
//
//    private int mSlotIndex;
//    private Context mContext;
//
//    public DualSimCellInfoCallback(int slotIndex,Context mContext) {
//
//        mSlotIndex = slotIndex;
//        mContext = this.mContext;
//    }
//
//    @Override
//    public void onCellInfo(List<CellInfo> cellInfoList) {
//        for (CellInfo cellInfo : cellInfoList) {
//            if (cellInfo instanceof CellInfoGsm) {
//                CellInfoGsm cellInfoGsm = (CellInfoGsm) cellInfo;
//                if (cellInfoGsm.getCellIdentity().getPsc() != CellInfo.UNAVAILABLE) {
//                    // Handle GSM cell info here
//                }
//            } else if (cellInfo instanceof CellInfoWcdma) {
//                // Handle WCDMA cell info here
//            } else if (cellInfo instanceof CellInfoLte) {
//                // Handle LTE cell info here
//            }
//        }
//    }
//
//    public void registerCallback() {
//        SubscriptionManager.from(mContext).addOnSubscriptionsChangedListener(mSubscriptionListener);
//        TelephonyManager telephonyManager = (TelephonyManager) mContext.getSystemService(Context.TELEPHONY_SERVICE);
//        telephonyManager.requestCellInfoUpdate(mContext.getMainExecutor(), this);
//    }
//
//    public void unregisterCallback() {
//        SubscriptionManager.from(mContext).removeOnSubscriptionsChangedListener(mSubscriptionListener);
//        TelephonyManager telephonyManager = (TelephonyManager) mContext.getSystemService(Context.TELEPHONY_SERVICE);
//        telephonyManager.unregisterCellInfoCallback(this);
//    }
//
//    private final SubscriptionManager.OnSubscriptionsChangedListener mSubscriptionListener = new SubscriptionManager.OnSubscriptionsChangedListener() {
//        @Override
//        public void onSubscriptionsChanged() {
//            unregisterCallback();
//            registerCallback();
//        }
//    };
//}
