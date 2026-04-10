package com.volkswagen.androidfrontend

class RouteStarted {
    private var routeStarted: Boolean = false

    fun setRouteStarted(hasStarted : Boolean){
        routeStarted = hasStarted
    }
    fun getRouteStarted(): Boolean {
        return routeStarted
    }
}