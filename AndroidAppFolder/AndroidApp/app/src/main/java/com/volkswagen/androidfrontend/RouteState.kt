package com.volkswagen.androidfrontend
/*
Getting the route state for safe walk
 */
class RouteState {
    private var routeState = ""

     fun setState(state : String){
        routeState = state
    }
     fun getState(): String {
        return routeState
    }

}