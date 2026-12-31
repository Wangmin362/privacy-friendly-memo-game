#!/usr/bin/env bash
: "${work:?build directory}"
model=../app/src/main/java/org/secuso/privacyfriendlymemory/model
cp "$model/MemoGameDeck.java" "$work/src/"
sed -e '/import androidx.annotation.DrawableRes;/d' -e 's/@DrawableRes //g' "$model/MemoGameCard.java" >"$work/src/MemoGameCard.java"
cp ../LICENSE.md "$work/assets/"
cp Round.java "$work/src/"
