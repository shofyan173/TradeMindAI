package com.trademindai.accessibility
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
class ScreenReaderService : AccessibilityService() {
 override fun onAccessibilityEvent(event: AccessibilityEvent?) {
  if(event==null)return
  val root=rootInActiveWindow?:return
  val found=mutableListOf<String>(); collect(root,found); lastText=found.distinct().take(60); root.recycle()
 }
 private fun collect(n: AccessibilityNodeInfo, out: MutableList<String>) {
  if(!n.isVisibleToUser || n.isPassword)return
  n.text?.toString()?.trim()?.takeIf{it.isNotEmpty()}?.let(out::add)
  n.contentDescription?.toString()?.trim()?.takeIf{it.isNotEmpty()}?.let(out::add)
  for(i in 0 until n.childCount){ val c=n.getChild(i)?:continue; collect(c,out); c.recycle() }
 }
 override fun onInterrupt()=Unit
 companion object { @Volatile var lastText: List<String> = emptyList(); private set }
}
