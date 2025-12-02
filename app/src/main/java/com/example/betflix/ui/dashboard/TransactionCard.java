package com.example.betflix.ui.dashboard;

import android.content.Context;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.betflix.Betflix;
import com.example.betflix.R;
import com.example.betflix.Util;
import com.example.betflix.ui.CardData;
import com.example.betflix.ui.CardLayout;
import com.example.betflix.ui.wallet.Belonging;
import com.example.betflix.ui.wallet.MoneySource;
import com.example.betflix.ui.wallet.WalletManager;

public class TransactionCard extends CardLayout {
    Transaction trData;
    String timestamp, amountTxt;

    public TransactionCard(Context context) { super(context); }

    public TransactionCard bind(Transaction tr) {
        this.data = new CardData(CardData.Type.TRANSACTION);
        this.trData = tr;

        setupData();
        setupStyle();
        applyData();

        return this;
    }

    @Override
    public void reset() {
        super.reset();
    }

    @Override
    public void setupStyle() {
        super.setupStyle();
        iconxView.setVisibility(GONE);
        cardView.setBackgroundColor(Color.TRANSPARENT);
        cardView.setStrokeColor(Color.TRANSPARENT);
    }

    public void setupData() {
        timestamp = Betflix.util().getTimeFrom(System.currentTimeMillis() - trData.timestamp) + " ago";
        amountTxt = Util.formatAmount(trData.amount);

        switch (trData.type) {
            case LOSS: lossStyle(); break;
            case WIN: winStyle(); break;
            case SOLD: soldStyle(); break;
            case WELFARE: welfareStyle(); break;
            case QUIZ: quizStyle(); break;
            case WAGER: wagerStyle(); break;
            case QUIT: quitStyle(); break;
            case BROKE: brokeStyle(); break;
        }
    }

    public void lossStyle() {
        data.type = CardData.Type.CRITICAL;
        data.setTitle("Lost " + amountTxt);
        data.setDescription(trData.category + " • Used " + trData.source);
        data.setIconRes(R.drawable.roulette_icon);
        data.setBadgeText("-$" + -trData.amount);
        data.setSubtext(0, null, "Time • " + timestamp);
    }

    public void winStyle() {
        data.type = CardData.Type.SUCCESS;
        data.setTitle("Won " + amountTxt);
        data.setIconRes(R.drawable.roulette_icon);
        data.setDescription(trData.category + " • Added to " + trData.source);
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, "Time • " + timestamp);
    }

    public void soldStyle() {
        data.type = CardData.Type.SUCCESS;
        data.setTitle("Sold " + trData.category + " for +" + amountTxt);
        data.setDescription("Belongings • Amount added to pocket");
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, "Time • " + timestamp);

        data.setIconRes(getDrawable(Betflix.wallet().belongings.get(trData.category).icon));
    }

    public void welfareStyle() {
        data.type = CardData.Type.SUCCESS;
        data.setTitle("Claimed Welfare " + amountTxt);
        data.setDescription("Welfare • Amount added to pocket");
        data.setIconRes(R.drawable.landmark);
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, "Time • " + timestamp);
    }

    public void quizStyle() {
        data.type = CardData.Type.INFO;
        data.setIconRes(R.drawable.book);
        data.setTitle("Quiz " + trData.category + " complete!");
        data.setDescription(amountTxt + " • Amount added to pocket");
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, "Time • " + timestamp);
    }

    public void wagerStyle() {
        data.type = CardData.Type.STAT;
        data.setTitle("Wager of  " + trData.amount + " on " + trData.category);
        data.setDescription("New bet • Used " + trData.source);
        data.setIconRes(R.drawable.roulette_icon);
        data.setBadgeText("$" + trData.amount);
        data.setSubtext(0, null, "Time • " + timestamp);
    }

    public void quitStyle() {
        data.type = CardData.Type.STAT;
        data.setTitle("Left game of " + trData.category);
        data.setDescription("$0 was deducted");
        data.setIconRes(R.drawable.arrow_hyperlink);
        data.setBadgeText("Left");
        data.setSubtext(0, null, "Time • " + timestamp);
    }

    public void brokeStyle() {
        data.type = CardData.Type.CRITICAL;
        data.setTitle("Balance depleted for " + trData.source);
        data.setDescription("You've exhausted this funding");
        data.setBadgeText("$0");
        data.setSubtext(0, null, "Time • " + timestamp);
        data.setIconRes(getDrawable(Betflix.wallet().moneySources.get(trData.source).icon));
    }

    private int getDrawable(String name) {
        return getContext()
                .getResources()
                .getIdentifier(name, "drawable", getContext().getPackageName());
    }
}
