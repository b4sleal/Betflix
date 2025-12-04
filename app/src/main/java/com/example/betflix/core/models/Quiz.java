package com.example.betflix.core.models;

import java.util.ArrayList;
import java.util.List;

public class Quiz {
    public enum Status { AVAILABLE, ACTIVE, COMPLETED, FAILED, UNAVAILABLE }
    public enum Type { SELECT, MULTIPLE_CHOICE, TRUE_OR_FALSE }
    public enum Answer { CORRECT, WRONG, EMPTY }
    public int id;
    public String title;
    public String description;
    public int icon;
    public long timestamp = 0;
    public String eduLink;
    public int reward;
    int awareness;
    public Status status = Status.AVAILABLE;
    public List<List<String>> answers = new ArrayList<>();
    public List<Type> types = new ArrayList<>();
    public List<String> questions = new ArrayList<>();
    public List<List<String>> options = new ArrayList<>();
    public List<List<String>> solutions = new ArrayList<>();

    public Quiz(Status status) {
        this.status = status;
    }

    public Quiz setId(int id) {
        this.id = id;
        return this;
    }

    public Quiz setStatus(Status status) {
        this.status = status;
        return this;
    }

    public Quiz setReward(int reward) {
        this.reward = reward;
        return this;
    }

    public Quiz setEduLink(String eduLink) {
        this.eduLink = eduLink;
        return this;
    }

    public Quiz setTitle(String title) {
        this.title = title;
        return this;
    }

    public Quiz setDescription(String description) {
        this.description = description;
        return this;
    }

    public Quiz setIcon(int icon) {
        this.icon = icon;
        return this;
    }

    public Quiz setQuestions(String questions) {
        List<List<String>> list = parseDoubleArray(questions);

        for (List<String> l : list) {
            this.types.add(Type.valueOf(l.get(0)));
            this.questions.add(l.get(1));
        }

        return this;
    }

    public Quiz setOptions(String options) {
        this.options = parseDoubleArray(options);
        return this;
    }

    public Quiz setTimestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public Quiz setAnswers(String answers) {
        this.answers = parseDoubleArray(answers);
        return this;
    }

    public Quiz setAnswers(List<List<String>> answers) {
        this.answers = answers;
        return this;
    }

    public Quiz setSolutions(String solutions) {
        this.solutions = parseDoubleArray(solutions);
        return this;
    }

    public boolean compareAnswers(List<String> ans, int q) {
        if (solutions.get(q).size() != ans.size()) return false;

        for (String s: ans) {
            if (!solutions.get(q).contains(s)) return false;
        }

        return true;
    }

    public static List<List<String>> parseDoubleArray(String str) {
        List<List<String>> list = new ArrayList<>();

        for (String block : str.split(";")) {
            List<String> list2 = new ArrayList<>();
            if (block.isEmpty()) continue;

            for (String opt : block.split("\\|")) {
                list2.add(opt.trim());
            }

            if (list2.isEmpty()) continue;
            list.add(list2);
        }

        return list;
    }

    public static String parseDoubleArrayString(List<List<String>> data) {
        StringBuilder sb = new StringBuilder();
        if (data.isEmpty()) return "";

        for (int i = 0; i < data.size(); i++) {
            List<String> inner = data.get(i);

            if (i > 0) sb.append(",");

            for (int j = 0; j < inner.size(); j++) {
                if (j > 0) sb.append("|");
                sb.append(inner.get(j));
            }
        }

        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("Quiz {\n");
        sb.append("  id=").append(id).append("\n");
        sb.append("  name=").append(title).append("\n");
        sb.append("  eduLink=").append(eduLink).append("\n");
        sb.append("  status=").append(status).append("\n");
        sb.append("  timestamp=").append(timestamp).append("\n");

        sb.append("  types=").append(types).append("\n");
        sb.append("  questions=").append(questions).append("\n");
        sb.append("  options=").append(options).append("\n");
        sb.append("  solutions=").append(solutions).append("\n");
        sb.append("  answers=").append(answers).append("\n");
        sb.append("}");

        return sb.toString();
    }
}