package ru.smak.fractal05_405_2026.task10

import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.CancellationException
import kotlin.math.roundToInt

fun interface FrameRenderer {
    fun render(viewport: Viewport, width: Int, height: Int): BufferedImage
}

/** Call from a background worker. FFmpeg must be installed or its absolute path supplied. */
object VideoExporter {
    fun export(keys: List<Viewport>, durationSeconds: Double, fps: Int, width: Int, height: Int,
               output: File, renderer: FrameRenderer, ffmpeg: String = "ffmpeg",
               onProgress: (Int,Int)->Unit = {_,_->}, isCancelled: ()->Boolean = {false}) {
        require(durationSeconds.isFinite() && durationSeconds>0 && fps in 1..120)
        require(width in 1..4096 && height in 1..4096 && width%2==0 && height%2==0)
        require(durationSeconds*fps<=100_000)
        val count=(durationSeconds*fps).roundToInt()
        require(count>=keys.size && keys.size>=2)
        val target=output.absoluteFile
        require(target.extension.equals("avi",true))
        val frames=AnimationInterpolator(keys,width,height).frames(count)
        val temp=Files.createTempFile(target.parentFile.toPath(),"tour-",".avi").toFile()
        val log=Files.createTempFile("tour-ffmpeg-",".log").toFile()
        var process: Process?=null
        try {
            val p=ProcessBuilder(ffmpeg,"-hide_banner","-loglevel","error","-y","-f","rawvideo","-pixel_format","rgb24",
                "-video_size","${width}x${height}","-framerate",fps.toString(),"-i","pipe:0","-an","-c:v","mjpeg","-q:v","3","-threads","2",temp.path)
                .redirectError(log).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
            process=p
            val row=IntArray(width); val bytes=ByteArray(width*3)
            onProgress(0,count)
            p.outputStream.buffered().use { stream ->
                for((i,view) in frames.withIndex()) {
                    if(isCancelled() || Thread.currentThread().isInterrupted) throw CancellationException()
                    val image=renderer.render(view,width,height)
                    require(image.width==width && image.height==height)
                    for(y in 0 until height) {
                        image.getRGB(0,y,width,1,row,0,width)
                        for(x in 0 until width) { val c=row[x]; bytes[x*3]=(c ushr 16).toByte(); bytes[x*3+1]=(c ushr 8).toByte(); bytes[x*3+2]=c.toByte() }
                        stream.write(bytes)
                    }
                    onProgress(i+1,count)
                }
            }
            while(!p.waitFor(100,java.util.concurrent.TimeUnit.MILLISECONDS)) if(isCancelled() || Thread.currentThread().isInterrupted) throw CancellationException()
            check(p.exitValue()==0) { "FFmpeg: ${log.readText()}" }
            if(isCancelled() || Thread.currentThread().isInterrupted) throw CancellationException()
            Files.move(temp.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING)
        } finally { process?.let { if(it.isAlive) { it.destroyForcibly(); it.waitFor() } }; temp.delete(); log.delete() }
    }
}
