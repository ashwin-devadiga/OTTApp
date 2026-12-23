package com.example.ottapp.core.common.mvi

interface State

interface Action

/** One-shot UI commands — not sticky state. */
interface Effect

fun interface Reducer<S : State, A : Action> {
    fun reduce(state: S, action: A): S
}
