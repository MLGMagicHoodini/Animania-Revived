package com.mlgmagichoodini.animania.api.interfaces;

import com.mlgmagichoodini.animania.common.entities.generic.ai.GenericAIPlay;

public interface IPlaying {
    GenericAIPlay<?, ?> getPlayAI();
}