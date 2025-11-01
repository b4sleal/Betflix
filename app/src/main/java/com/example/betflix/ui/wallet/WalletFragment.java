package com.example.betflix.ui.wallet;

import android.os.Bundle;
import android.widget.GridLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.betflix.R;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link WalletFragment#newInstance} factory method to
 * create an instance of this fragment.
 *
 */
public class WalletFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private GridLayout gridLayout;

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public WalletFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment Wallet.
     */
    // TODO: Rename and change types and number of parameters
    public static WalletFragment newInstance(String param1, String param2) {
        WalletFragment fragment = new WalletFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }


    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_wallet, container, false);
        gridLayout = view.findViewById(R.id.sourceOfMoneyGrid);

        addWalletCards();
        return view;
    }

    private void addWalletCards() {
        List<WalletCardData> cards = new ArrayList<>();

        cards.add(new WalletCardData("Credit Card", "$1,000.00", R.drawable.credit_card, 10, WalletMoneySource.CardState.SELECTED));
        cards.add(new WalletCardData("Work Embezzlement", "$7,000.00", R.drawable.business, 70, WalletMoneySource.CardState.AVAILABLE));
        cards.add(new WalletCardData("Family Loans", "$2,600.00", R.drawable.hand_heart, 60, WalletMoneySource.CardState.AVAILABLE));
        cards.add(new WalletCardData("University Tuition", "$5,000.00", R.drawable.graduation_cap, 100, WalletMoneySource.CardState.USED));

        for (WalletCardData data : cards) {
            WalletMoneySource card = new WalletMoneySource(requireContext());
            card.setTitle(data.title);
            card.setAmount(data.amount);
            card.setIcon(data.iconRes);
            card.setProgress(data.progress);
            card.setCardState(data.state);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            card.setLayoutParams(params);

            gridLayout.addView(card);
        }
    }

    public class WalletCardData {
        public String title;
        public String amount;
        public int iconRes;
        public int progress; // if applicable
        public WalletMoneySource.CardState state;

        public WalletCardData(String title, String amount, int iconRes, int progress, WalletMoneySource.CardState state) {
            this.title = title;
            this.amount = amount;
            this.iconRes = iconRes;
            this.progress = progress;
            this.state = state;
        }
    }
}