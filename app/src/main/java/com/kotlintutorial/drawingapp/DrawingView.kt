package com.kotlintutorial.drawingapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.graphics.Color
import android.text.method.Touch
import android.view.MotionEvent

/*We inherited from view class because if you want your class
to be treated from the android system as a view
you need to inherit from the view class as it
contains the functions needed to for the android system
to recognize this class a view
*/
class DrawingView(context :Context, attrs: AttributeSet): View(context,attrs) {
    //drawing path
    private lateinit var drawPath:FingerPath //defines what to draw
    private lateinit var canvasPaint: Paint //defines how to draw
    //Defines how to draw
    private lateinit var drawPaint: Paint
    private var color = Color.BLACK
    private lateinit var canvas: Canvas //Canvas class holds the draw calls
    private lateinit var canvasBitmap:Bitmap
    private var brushSize:Float = 0.toFloat()

    //To draw something you need 4 basics components
    //Bitmap to hold pixels
    //Canvas to hold the draw calls written to the bitmap
    //Drawing primitive e.g: path,text bitmap and paint to describe color and styles for the drawing
    //Paint to describe color,

    /*Canvas is the drawing surface for waht you are drawing
    and displays your drawing to the actual view,
    canvas is the middleman that abstracts away the nuacnes
    of the writing directly to the underlying view
     */

    /*The paint object holds the style and color information, holds the color,style,
    font and so forth for each shape you draw
    */

    /*
    The path allows you to decide the direction of the drawing, it consists geometric paths
    conisted of straight lines, quadratic and cubic curves
     */

    /*
    * Difference between canvas and paint
    * is that canvas provides what to draw
    * and paint provides how to draw for example
    * canvas provides a method to draw a line
    * paint provides methods define the line colour
    * canvas has method to draw a rectangle
    * paint provides methods to fill the rectangle
    * or leave it empty
    * canvas define shapes you can draw
    * paint defines color, style font and so forth
    * */


    init{
        setupDrawing()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) { //Called when the size of the view changes
        super.onSizeChanged(w, h, oldw, oldh) //Calls the function in super class, makes sure the changes are reflected here as well
        canvasBitmap = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888) //New bitmap created with ARGB_888 which allows 32 bit color information per pixel
        canvas = Canvas(canvasBitmap) //The bitmap is then used to create a canvas, a canvas is an object that provides functions for drawing ona  bitmap
    }

    //this function will be called by the system when the user is going to touch the screen
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        val touchX = event?.x //touch event of x coordinate
        val touchY = event?.y //touch event of y coordinate
        when(event?.action){
            // this event will be fired when the user put finger on the screen
            MotionEvent.ACTION_DOWN -> {
                drawPath.color = color
                drawPath.brushThickness = brushSize.toFloat()

                drawPath.reset() //Resetting path before we set initial point
                drawPath.moveTo(touchX!!,touchY!!)
            }

            //the event will be fired when the user starts to move its finger
            //this will be fired conitnually until user pickup the finger
            MotionEvent.ACTION_MOVE ->{
                drawPath.lineTo(touchX!!,touchY!!) //the line is sighted to the draw path and moves to touchY and touchX
            }

            //this event will be fired when the user pick up the finger from screen
            MotionEvent.ACTION_UP ->{
                drawPath = FingerPath(color,brushSize) //A new finger path created allowing the user to draw
            }
            else -> return false

        }
        invalidate() //refreshing the layout to reflect drawing changes
        return true //Indicates touch event successfully handled
    }

    override fun onDraw(canvas: Canvas) { //OnDraw will draw the bitmap on to the view function
        super.onDraw(canvas) //Calls the function to the super class
        canvas.drawBitmap(canvasBitmap,0f,0f,drawPaint) //This function draws on the canvas using canvasBitmap
        if(!drawPath.isEmpty){
            drawPaint.strokeWidth = drawPath.brushThickness
            drawPaint.color = drawPath.color
            canvas.drawPath(drawPath,drawPaint) //drawing path on canvas
        }
    }

    private fun setupDrawing(){ //Sets up the initial parameters for drawing on the scree
        drawPaint = Paint() //Instance of paint class and used to define style of drawing
        drawPath = FingerPath(color,brushSize) // stores the path of the user
        drawPaint.color = color //set to color.black to give the inital color to property in fingerPath
        drawPaint.style = Paint.Style.STROKE //makes the path a line and thin shape
        drawPaint.strokeJoin = Paint.Join.ROUND //Makes the path being drawn round
        drawPaint.strokeCap = Paint.Cap.ROUND //Makes the end of the path round

        canvasPaint = Paint(Paint.DITHER_FLAG) //Define the style of canvas, the paint.Dither_FLAG is used to smooth the colours being drawn
        brushSize = 20.toFloat() //Set the brush size to 20

    }


    internal inner class FingerPath(var color:Int, var brushThickness:Float): Path()
}