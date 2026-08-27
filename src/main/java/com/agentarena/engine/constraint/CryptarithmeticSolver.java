package com.agentarena.engine.constraint;

import java.util.*;

public class CryptarithmeticSolver {
    private final String word1;
    private final String word2;
    private final String result;
    private final Map<Character, Integer> solution;
    private int nodesEvaluated;

    public CryptarithmeticSolver(String word1, String word2, String result) {
        this.word1 = word1.toUpperCase().trim();
        this.word2 = word2.toUpperCase().trim();
        this.result = result.toUpperCase().trim();
        this.solution = new HashMap<>();
        this.nodesEvaluated = 0;
    }

    public boolean solve() {
        nodesEvaluated = 0;
        solution.clear();

        if (!isValidWord(word1) || !isValidWord(word2) || !isValidWord(result)) {
            return false;
        }
        if (result.length() < Math.max(word1.length(), word2.length())
                || result.length() > Math.max(word1.length(), word2.length()) + 1) {
            return false;
        }

        // Collect unique letters
        Set<Character> letterSet = new LinkedHashSet<>();
        for (char c : word1.toCharArray()) letterSet.add(c);
        for (char c : word2.toCharArray()) letterSet.add(c);
        for (char c : result.toCharArray()) letterSet.add(c);

        if (letterSet.size() > 10) return false; // Only digits 0-9

        List<Character> letters = new ArrayList<>(letterSet);

        // Leading letters cannot be 0
        Set<Character> nonZero = new HashSet<>();
        if (word1.length() > 1) nonZero.add(word1.charAt(0));
        if (word2.length() > 1) nonZero.add(word2.charAt(0));
        if (result.length() > 1) nonZero.add(result.charAt(0));

        boolean[] used = new boolean[10];
        return backtrack(letters, 0, used, nonZero);
    }

    private boolean isValidWord(String word) {
        return !word.isEmpty() && word.length() <= 18 && word.matches("[A-Z]+");
    }

    private boolean backtrack(List<Character> letters, int idx, boolean[] used, Set<Character> nonZero) {
        nodesEvaluated++;

        if (idx == letters.size()) {
            return checkSolution();
        }

        char letter = letters.get(idx);
        int start = nonZero.contains(letter) ? 1 : 0;

        for (int d = start; d <= 9; d++) {
            if (!used[d]) {
                used[d] = true;
                solution.put(letter, d);
                if (backtrack(letters, idx + 1, used, nonZero)) return true;
                solution.remove(letter);
                used[d] = false;
            }
        }
        return false;
    }

    private boolean checkSolution() {
        long v1 = wordToNumber(word1);
        long v2 = wordToNumber(word2);
        long vr = wordToNumber(result);
        return v1 + v2 == vr;
    }

    private long wordToNumber(String word) {
        long num = 0;
        for (char c : word.toCharArray()) {
            num = num * 10 + solution.getOrDefault(c, 0);
        }
        return num;
    }

    public Map<Character, Integer> getSolution() { return Map.copyOf(solution); }
    public int getNodesEvaluated() { return nodesEvaluated; }
}
