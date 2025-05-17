package com.example.keeplink.ai

import javax.inject.Inject


class AiRepositoryWrapper @Inject constructor(
    val aiRepository: AiRepository
) {

    val aiRep = aiRepository


}