(deffunction getField (?field)
  (get-member ?*renaming* ?field))
(deffunction callMethod (?name ?param)
  (call ?*renaming* ?name ?param))

(deffunction hasBlock (?obj)
  (if (callMethod hasBlock ?obj) then (return TRUE))
  (return FALSE))


(deftemplate definition
  (slot name
	(type OBJECT))
  (slot has-block
	(type ATOM)
	(default nil))
  (slot renamed-to
	(type OBJECT)
	(default unknown))
  (slot similarity
	(type INTEGER)
	;(range 0 100)
	(default 0)))


(deftemplate comparison
  (slot type
	(type ATOM))
      ;(allowed-values definition references block
  (slot name 
	(type OBJECT))
  (slot similar-to
	(type OBJECT))
  (slot similarity
	(type INTEGER)))


;;; init ;;;
(defrule init
  (initial-fact)
  =>
  ;(watch rules)
  (bind ?table (getField baseTable))
  (bind ?enum (call (call ?table getDefinitions) elements))
  (while (call ?enum hasMoreElements) do
	 (bind ?help (call ?enum nextElement))
	 (bind ?has-block (hasBlock ?help))
	 (assert (definition (name ?help) (has-block ?has-block)))
	 (call ?*renaming* putInMapping ?help)
	 ;(printout t "DEF: " (call ?help toString) crlf)
))


;;;;;;;;;;;;;;;;;
;;;   TOOLS   ;;;
;;;;;;;;;;;;;;;;;

; (defrule watch-comparison-facts
;   (comparison (name ?name) (type ?type)
; 	      (similar-to ?similar-to) (similarity ?similarity))
;   =>
;   (printout t "Fact " ?type ": " (call ?name toString) " -> " 
; 	    (call ?similar-to toString) "  sim: " ?similarity crlf))

;;;;;;;;;;;;;;;;;
;;;   RULES   ;;;
;;;;;;;;;;;;;;;;;

; create the facts!
(defrule create-facts
  ?fact <- (definition (name ?def) (has-block FALSE) (renamed-to unknown))
  =>
  (callMethod compareDefinition ?def)
  (callMethod compareReferences ?def))

(defrule create-facts-with-block
  ?fact <- (definition (name ?def) (has-block TRUE) (renamed-to unknown))
  =>
  (callMethod compareDefinition ?def)
  (callMethod compareReferences ?def)
  (callMethod compareBlock ?def))


(defrule rename1
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type definition) (name ?def) (similar-to ?other)
	      (similarity ?s1))
  (comparison (type references) (name ?def) (similar-to ?other)
	      (similarity ?s2&:(>= ?s2 25)))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3&:(>= ?s3 50)))
  (not (comparison (type definition) (name ?def) (similar-to ?&~other)
		   (similarity ?ss1&:(> ?ss1 ?s1))))
  (not (comparison (type references) (name ?def) (similar-to ?&~other)
		   (similarity ?ss2&:(> ?ss2 ?s2))))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  =>
  (printout t "Rule: 1 - " (call ?def toString) crlf)
  (modify ?fact (renamed-to ?other) (similarity (+ (/ ?s1 4) (/ ?s2 2)
						   (/ ?s3 4)))))


(defrule rename2
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type references) (name ?def) (similar-to ?other)
	      (similarity ?s2&:(>= ?s2 40)))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3&:(>= ?s3 60)))
  (not (comparison (type references) (name ?def) (similar-to ?&~other)
		   (similarity ?ss2&:(> ?ss2 ?s2))))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  =>
  (printout t "Rule: 2 - " (call ?def toString) crlf)
  (modify ?fact (renamed-to ?other) (similarity (+ (/ ?s2 2) (/ ?s3 2)))))


(defrule rename3
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type references) (name ?def) (similar-to ?other)
	      (similarity ?s3&:(>= ?s3 70)))
  (not (comparison (type references) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  =>
  (printout t "Rule: 3 - " (call ?def toString) crlf)
  (modify ?fact (renamed-to ?other) (similarity ?s3)))


(defrule rename4
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3&:(>= ?s3 70)))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  =>
  (printout t "Rule: 4 - " (call ?def toString) crlf)
  (modify ?fact (renamed-to ?other) (similarity ?s3)))


(defrule rename5
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type definition) (name ?def) (similar-to ?other)
	      (similarity ?s1))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3&:(>= ?s3 50)))
  (not (comparison (type definition) (name ?def) (similar-to ?&~other)
		   (similarity ?ss1&:(> ?ss1 ?s1))))
  (not (comparison (type block) (name ?def) (similar-to ?other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  =>
  (printout t "Rule: 5 - " (call ?def toString) crlf)
  (modify ?fact (renamed-to ?other) (similarity (+ (/ ?s1 2) (/ ?s3 2)))))


;;;;;;;;;;;;;;;;;
;;; checkout  ;;;
;;;;;;;;;;;;;;;;;

(defrule checkout-all
  ?fact <- (definition (name ?from) (renamed-to ?to&~unknown&~null)
	     (similarity ?sim))
  =>
  (printout t "+++ " (?from toString) " -> " (?to  toString) "  sim: " ?sim
	    "%" crlf)
  (retract ?fact)
  (call ?*renaming* putInMapping ?from ?to))




