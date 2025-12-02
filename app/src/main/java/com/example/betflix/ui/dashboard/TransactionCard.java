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
        timestamp = Betflix.util().getTimeFrom(System.currentTimeMillis() - trData.timestamp) + getContext().getString(R.string.ago);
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
        data.setTitle(getContext().getString(R.string.lost) + amountTxt);
        data.setDescription(trData.category + getContext().getString(R.string.used) + trData.source);
        data.setIconRes(R.drawable.roulette_icon);
        data.setBadgeText("-$" + -trData.amount);
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
    }

    public void winStyle() {
        data.type = CardData.Type.SUCCESS;
        data.setTitle(getContext().getString(R.string.won) + amountTxt);
        data.setIconRes(R.drawable.roulette_icon);
        data.setDescription(trData.category + getContext().getString(R.string.added_to) + trData.source);
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
    }

    public void soldStyle() {
        data.type = CardData.Type.SUCCESS;
        data.setTitle(getContext().getString(R.string.sold) + trData.category + getContext().getString(R.string.for_text) + amountTxt);
        data.setDescription(getContext().getString(R.string.belongings_amount_added_to_pocket));
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);

        data.setIconRes(getDrawable(Betflix.wallet().belongings.get(trData.category).icon));
    }

    public void welfareStyle() {
        data.type = CardData.Type.SUCCESS;
        data.setTitle(getContext().getString(R.string.claimed_welfare) + amountTxt);
        data.setDescription(getContext().getString(R.string.welfare_amount_added_to_pocket));
        data.setIconRes(R.drawable.landmark);
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
    }

    public void quizStyle() {
        data.type = CardData.Type.INFO;
        data.setIconRes(R.drawable.book);
        data.setTitle(getContext().getString(R.string.quiz) + trData.category + getContext().getString(R.string.complete));
        data.setDescription(amountTxt + getContext().getString(R.string.amount_added_to_pocket));
        data.setBadgeText("+$" + trData.amount);
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
    }

    public void wagerStyle() {
        data.type = CardData.Type.STAT;
        data.setTitle(getContext().getString(R.string.wager_of) + trData.amount + getContext().getString(R.string.on) + trData.category);
        data.setDescription(getContext().getString(R.string.new_bet_used) + trData.source);
        data.setIconRes(R.drawable.roulette_icon);
        data.setBadgeText("$" + trData.amount);
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
    }

    public void quitStyle() {
        data.type = CardData.Type.STAT;
        data.setTitle(getContext().getString(R.string.left_game_of) + trData.category);
        data.setDescription(getContext().getString(R.string._0_was_deducted));
        data.setIconRes(R.drawable.arrow_hyperlink);
        data.setBadgeText(getContext().getString(R.string.left));
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
    }

    public void brokeStyle() {
        data.type = CardData.Type.CRITICAL;
        data.setTitle(getContext().getString(R.string.balance_depleted_for) + trData.source);
        data.setDescription(getContext().getString(R.string.you_ve_exhausted_this_funding));
        data.setBadgeText("$0");
        data.setSubtext(0, null, getContext().getString(R.string.time) + timestamp);
        data.setIconRes(getDrawable(Betflix.wallet().moneySources.get(trData.source).icon));
    }

    private int getDrawable(String name) {
        return getContext()
                .getResources()
                .getIdentifier(name, "drawable", getContext().getPackageName());
    }
}
