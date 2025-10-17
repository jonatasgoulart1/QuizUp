package com.example.quiz_online.Adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quiz_online.ColorBlindHelper.ColorBlindMode;
import com.example.quiz_online.ColorBlindHelper;

import com.example.quiz_online.Models.UserScoreModel;
import com.example.quiz_online.R;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

public class UserScoreAdapter extends RecyclerView.Adapter<UserScoreAdapter.ViewHolder> {

    private Context context;
    private ArrayList<UserScoreModel> userScores;
    private ColorBlindMode colorBlindMode;

    public UserScoreAdapter(Context context, ArrayList<UserScoreModel> userScores) {
        this.context = context;
        this.userScores = userScores;
        this.colorBlindMode = ColorBlindHelper.getMode(context);
    }

    @NonNull
    @Override
    public UserScoreAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_score, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserScoreAdapter.ViewHolder holder, int position) {
        UserScoreModel model = userScores.get(position);

        holder.tvRank.setText("#" + (position + 1));
        holder.tvUsername.setText(model.getUsername() != null ? model.getUsername() : "Usuário");
        holder.tvScore.setText("Pontos: " + model.getScore() + " / " + model.getTotalQuestions());

        // Proteção contra timeTaken nulo
        long timeTaken = model.getTimeTaken() != 0 ? model.getTimeTaken() : 1;
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeTaken);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeTaken) -
                TimeUnit.MINUTES.toSeconds(minutes);
        holder.tvTime.setText(String.format("Tempo: %02d:%02d", minutes, seconds));




        switch (position) {
            case 0:
                holder.imgMedal.setVisibility(View.VISIBLE);
                holder.imgMedal.setImageResource(R.drawable.ic_gold_medal); // ícone ouro
                break;
            case 1:
                holder.imgMedal.setVisibility(View.VISIBLE);
                holder.imgMedal.setImageResource(R.drawable.ic_silver_medal); // prata
                break;
            case 2:
                holder.imgMedal.setVisibility(View.VISIBLE);
                holder.imgMedal.setImageResource(R.drawable.ic_bronze_medal); // bronze
                break;
            default:
                holder.imgMedal.setVisibility(View.GONE);
                break;
        }



        // Medalhas para os 3 primeiros


        // Aplica o esquema de cores (daltonismo)


      //  ColorBlindHelper.applyColorScheme(holder.itemView, context);

        applyTextColors(holder);
    }

    private void applyTextColors(ViewHolder holder) {
        switch (colorBlindMode) {
            case DEUTERANOPIA:
                holder.tvUsername.setTextColor(Color.parseColor("#000000"));
                break;
            case PROTANOPIA:
                holder.tvUsername.setTextColor(Color.parseColor("#333333"));
                break;
            case TRITANOPIA:
                holder.tvUsername.setTextColor(Color.parseColor("#666666"));
                break;
            case NORMAL:
            default:
                holder.tvUsername.setTextColor(Color.BLACK);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return userScores.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvUsername, tvScore, tvTime;
        ImageView imgMedal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvTime = itemView.findViewById(R.id.tvTime);
            imgMedal = itemView.findViewById(R.id.imgMedal);
        }
    }
}
