package com.ute.signlearnai

import org.junit.Test

class V8CoreCheckTest {
    @Test fun catalogAndRules() {
    fun flat(dx:Float=0f,dy:Float=0f):RuleHand {
        val coords=mutableListOf(RulePoint(100f,190f),RulePoint(84f,168f),RulePoint(74f,150f),RulePoint(78f,138f),RulePoint(91f,140f))
        listOf(82f,95f,108f,121f).forEach { x ->
            coords.add(RulePoint(x,139f));coords.add(RulePoint(x,112f));coords.add(RulePoint(x,90f));coords.add(RulePoint(x,70f))
        }
        return RuleHand(coords.map{RulePoint(it.x+dx,it.y+dy)})
    }
    val all=SignDataRepository.getAllLessons()
    check(all.size==44 && all.map{it.id}.distinct().size==44)
    check(all.count{V8Catalog.supported(it.id)}==42)
    for(topic in listOf("FAMILY","GREETINGS","EMOTIONS","WORK","DAILY","NUMBERS"))check(SignDataRepository.getLessonsByTopic(topic).size==5)
    check(V8Catalog.passed("alpha_a",75));check(!V8Catalog.passed("family_bo",75));check(V8Catalog.passed("family_bo",100))
    check(flat().shape("FLAT"));check(!flat().shape("FIST"))
    val parent=RuleSession(V8Catalog.rules("family_bo")!!)
    repeat(5){check(!parent.update(listOf(flat()),null,it*150L+1000).done)}
    check(!parent.result().hasSample)
    val face=FaceAnchor(90f,20f,50f)
    repeat(3){parent.update(listOf(flat()),face,3000L+it*150)}
    check(parent.result().done && parent.result().score==100)
    parent.reset();repeat(4){parent.update(emptyList(),face,5000L+it*150)};check(!parent.result().done)
    repeat(4){parent.update(listOf(flat(200f)),face,6000L+it*150)};check(!parent.result().done)
    val sequence=RuleSession(listOf(RuleStage("FLAT","CHEST","ONE","NONE","start"),RuleStage("FLAT","CHEST","ONE","DOWN","move")))
    val f=FaceAnchor(95f,15f,50f)
    repeat(3){sequence.update(listOf(flat()),f,7000L+it*150)}
    check(sequence.result().completed==1)
    repeat(5){sequence.update(listOf(flat()),f,8000L+it*150)}
    check(!sequence.result().done)
    repeat(3){sequence.update(listOf(flat(0f,24f)),f,9000L+it*150)}
    check(sequence.result().done)
    sequence.reset();check(!sequence.result().done)
    println("PASS: catalog 44 lessons / 42 supported; synthetic static, face missing, wrong position, motion sequence, reset, threshold checks.")
}

}
