package ru.smak.fractal05_405_2026.task10

import kotlin.math.*

data class Viewport(val xMin: Double, val xMax: Double, val yMin: Double, val yMax: Double) {
    init { require(listOf(xMin,xMax,yMin,yMax).all { it.isFinite() }); require(xMax>xMin && yMax>yMin && (xMax-xMin).isFinite() && (yMax-yMin).isFinite()) }
    val width get() = xMax-xMin
    val height get() = yMax-yMin
    val cx get() = xMin+width/2
    val cy get() = yMin+height/2
    fun fit(w: Int,h: Int): Viewport {
        require(w>0 && h>0)
        val r=w.toDouble()/h
        return centered(cx,cy,max(width,height*r),r)
    }
    companion object {
        fun centered(x: Double,y: Double,w: Double,r: Double): Viewport = Viewport(x-w/2,x+w/2,y-w/r/2,y+w/r/2)
    }
}

/** Interpolate center and log(width) with shape-preserving cubic Hermite curves. */
class AnimationInterpolator(keys: List<Viewport>, private val w: Int, private val h: Int) {
    private val fitted=keys.map { it.fit(w,h) }
    init { require(fitted.size>=2 && w>0 && h>0) }
    fun frames(count: Int): Sequence<Viewport> {
        require(count>=fitted.size)
        val segments=fitted.lastIndex
        val times=DoubleArray(fitted.size)
        for(i in 0 until segments) times[i+1]=times[i]+(count-1)/segments+if(i<(count-1)%segments) 1 else 0
        val x=Curve(fitted.map { it.cx },times)
        val y=Curve(fitted.map { it.cy },times)
        val logScale=Curve(fitted.map { ln(it.width) },times)
        return sequence {
            for(i in 0 until segments) {
                val steps=(times[i+1]-times[i]).toInt()
                yield(fitted[i])
                for(j in 1 until steps) {
                    val t=j.toDouble()/steps
                    yield(Viewport.centered(x.at(i,t),y.at(i,t),exp(logScale.at(i,t)),w.toDouble()/h))
                }
            }
            yield(fitted.last())
        }
    }
    private class Curve(private val v: List<Double>, time: DoubleArray) {
        private val h=DoubleArray(v.size-1) { time[it+1]-time[it] }
        private val d=DoubleArray(v.size-1) { (v[it+1]-v[it])/h[it] }
        // A shared derivative at each inner knot; zero slope at reversals and endpoints.
        private val m=DoubleArray(v.size) { i ->
            if(i==0 || i==v.lastIndex || d[i-1]==0.0 || d[i]==0.0 || sign(d[i-1])!=sign(d[i])) 0.0
            else { val a=2*h[i]+h[i-1]; val b=h[i]+2*h[i-1]; (a+b)/(a/d[i-1]+b/d[i]) }
        }
        fun at(i: Int,t: Double): Double {
            val t2=t*t; val t3=t2*t
            return v[i]+(3*t2-2*t3)*(v[i+1]-v[i])+(t3-2*t2+t)*h[i]*m[i]+(t3-t2)*h[i]*m[i+1]
        }
    }
}
