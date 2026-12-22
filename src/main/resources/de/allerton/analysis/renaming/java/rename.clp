; java renaming rules

; constants:
(defglobal
  ?*DIVblock* = 30
  ?*BOUNDdrb* = 60
  ?*BOUNDdr* = 70
  ?*BOUNDdb* = 70
  ?*RELEVANCEdb* = 10
  ?*BOUNDrb* = 70
  ?*BOUNDr* = 66
  ?*BOUNDb* = 85
  ?*RELEVANCEb* = 5)

(deffunction getField (?field)
  (get-member ?*renaming* ?field))
(deffunction callMethod (?name ?param)
  (call ?*renaming* ?name ?param))

(deffunction getType (?obj)
  (if (callMethod isVariable ?obj) then (return variable))
  (if (callMethod isMethod ?obj) then (return method))
  (if (callMethod isClass ?obj) then (return class))
  (if (callMethod isLabel ?obj) then (return label))
  (return nil))


(deftemplate definition
  (slot name
	(type OBJECT))
  (slot type
	(type ATOM)
	;(allowed-values unknown class method variable label)
	(default unknown))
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
      ;(allowed-values definition references block signature parameters? type?
  (slot name 
	(type OBJECT))
  (slot similar-to
	(type OBJECT))
  (slot similarity
	(type INTEGER))
  (slot relevance
        (type INTEGER)))


;;; init ;;;
(defrule init
  (initial-fact)
  =>
;  (watch rules)
  (bind ?table (getField baseTable))
  (bind ?enum (call (call ?table getDefinitions) elements))
  (while (call ?enum hasMoreElements) do
	 (bind ?help (call ?enum nextElement))
	 (bind ?type (getType ?help))
	 ;(printout t "DEF: " (call ?help toString) " - " ?type crlf)
	 (if (neq ?type nil)
	     then
	   (assert (definition (name ?help) (type ?type)))
	   (call ?*renaming* putInMapping ?help)
	   (call de.allerton.analysis.renaming.RenamingStatistics countDefinition);

)))

;(defrule first-check
;  (definition (name ?def))
;  =>
;  (bind ?otherDef (call (getField variantTable) findSignature
;			(call ?def getSignature)))
;  (if (neq ?otherDef nil)
;      then 
;    (assert (comparison (name ?def) (type sig) (similar-to ?otherDef)
;			(similarity 100)))))

;;;;;;;;;;;;;;;;;
;;;   TOOLS   ;;;
;;;;;;;;;;;;;;;;;

;(defrule watch-comparison-facts
;  (comparison (name ?name) (type ?type) (similar-to ?similar-to)
;	      (similarity ?similarity) (relevance ?relevance))
;  =>
;  (printout t "Fact " ?type ": " (call ?name toString) " -> " 
;   	    (call ?similar-to toString) "  sim: " ?similarity "  rel: "
;	    ?relevance crlf))

;;;;;;;;;;;;;;;;;
;;;  LABELS   ;;;
;;;;;;;;;;;;;;;;;

; create the facts!
(defrule facts-for-labels
  ?fact <- (definition (name ?def) (type label) (renamed-to unknown))
  =>
  (callMethod compareDefinition ?def)
  (callMethod compareReferences ?def))

;;;;;;;;;;;;;;;;;
;;; VARIABLES ;;;
;;;;;;;;;;;;;;;;;

; create the facts!
(defrule facts-for-variables
  ?fact <- (definition (name ?def) (type variable) (renamed-to unknown))
  =>
  (callMethod compareDefinition ?def)
  (callMethod compareReferences ?def))

;;;;;;;;;;;;;;;;
;;;  CLASSES  ;;;
;;;;;;;;;;;;;;;;;

; create the facts!
(defrule facts-for-classes
  ?fact <- (definition (name ?def) (type class) (renamed-to unknown))
  =>
  (callMethod compareDefinition ?def)
  (callMethod compareReferences ?def)
  (callMethod compareBlock ?def))

;;;;;;;;;;;;;;;;;
;;;  METHODS  ;;;
;;;;;;;;;;;;;;;;;

; create the facts!
(defrule facts-for-methods
  ?fact <- (definition (name ?def) (type method) (renamed-to unknown))
  =>
  (callMethod compareDefinition ?def)
  (callMethod compareReferences ?def)
  (callMethod compareBlock ?def))

;;;;;;;;;;;;;;;;;;;;;;
;;; All the RULES: ;;;
;;;;;;;;;;;;;;;;;;;;;;

(defrule renameDRB
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type definition) (name ?def) (similar-to ?other)
	      (similarity ?s1))
  (comparison (type references) (name ?def) (similar-to ?other)
	      (similarity ?s2) (relevance ?r2))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3) (relevance ?r3))
  (not (comparison (type definition) (name ?def) (similar-to ?&~other)
		   (similarity ?ss1&:(> ?ss1 ?s1))))
  (not (comparison (type references) (name ?def) (similar-to ?&~other)
		   (similarity ?ss2&:(> ?ss2 ?s2))))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  (test (>= (/ (+ ?s1 (* ?s2 ?r2) (* ?s3 (/ ?r3 ?*DIVblock*)))
	       (+ 1 ?r2 (/ ?r3 ?*DIVblock*)))
	    ?*BOUNDdrb*))
  =>
  (bind ?sim (/ (+ ?s1 (* ?s2 ?r2) (* ?s3 (/ ?r3 ?*DIVblock*)))
		(+ 1 ?r2 (/ ?r3 ?*DIVblock*))))
;  (printout t "Rule: DRB - " (call ?def toString) " " ?sim crlf)
  (modify ?fact (renamed-to ?other) (similarity ?sim)))


(defrule renameDR
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type definition) (name ?def) (similar-to ?other)
	      (similarity ?s1))
  (comparison (type reference) (name ?def) (similar-to ?other)
	      (similarity ?s2) (relevance ?r2))
  (not (comparison (type definition) (name ?def) (similar-to ?&~other)
		   (similarity ?ss1&:(> ?ss1 ?s1))))
  (not (comparison (type reference) (name ?def) (similar-to ?&~other)
		   (similarity ?ss2&:(> ?ss2 ?s2))))
  (test (>= (/ (+ ?s1 (* ?s2 ?r2)) (+ 1 ?r2)) ?*BOUNDdr*))
  =>
  (bind ?sim (/ (+ ?s1 (* ?s2 ?r2)) (+ 1 ?r2)))
;  (printout t "Rule: DR - " (call ?def toString) " " ?sim crlf)
  (modify ?fact (renamed-to ?other) (similarity ?sim)))


(defrule renameRB
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type references) (name ?def) (similar-to ?other)
	      (similarity ?s2) (relevance ?r2))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3) (relevance ?r3))
  (not (comparison (type references) (name ?def) (similar-to ?&~other)
		   (similarity ?ss2&:(> ?ss2 ?s2))))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  (test (>= (/ (+ (* ?s2 ?r2) (* ?s3 (/ ?r3 ?*DIVblock*)))
	       (+ ?r2 (/ ?r3 ?*DIVblock*)))
	    ?*BOUNDrb*))
  =>
  (bind ?sim (/ (+ (* ?s2 ?r2) (* ?s3 (/ ?r3 ?*DIVblock*)))
		(+ ?r2 (/ ?r3 ?*DIVblock*))))
;  (printout t "Rule: RB - " (call ?def toString) " " ?sim crlf)
  (modify ?fact (renamed-to ?other) (similarity ?sim)))


(defrule renameR
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type references) (name ?def) (similar-to ?other)
	      (similarity ?s2&:(>= ?s2 ?*BOUNDr*)))
  (not (comparison (type references) (name ?def) (similar-to ?&~other)
		   (similarity ?ss2&:(> ?ss2 ?s2))))
  =>
;  (printout t "Rule: R - " (call ?def toString) " " ?s2 crlf)
  (modify ?fact (renamed-to ?other) (similarity ?s2)))


(defrule renameDB
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type definition) (name ?def) (similar-to ?other)
	      (similarity ?s1))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3) (relevance ?r3&:(>= ?r3 ?*RELEVANCEdb*)))
  (not (comparison (type definition) (name ?def) (similar-to ?&~other)
		   (similarity ?ss1&:(> ?ss1 ?s1))))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  (test (>= (/ (+ ?s1 (* ?s3 (/ ?r3 ?*DIVblock*))) (+ 1 (/ ?r3 ?*DIVblock*)))
	    ?*BOUNDdb*))
  =>
  (bind ?sim (/ (+ ?s1 (* ?s3 (/ ?r3 ?*DIVblock*))) (+ 1 (/ ?r3 ?*DIVblock*))))
;  (printout t "Rule: DB - " (call ?def toString) " " ?sim crlf)
  (modify ?fact (renamed-to ?other) (similarity ?sim)))


(defrule renameB
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type block) (name ?def) (similar-to ?other)
	      (similarity ?s3&:(>= ?s3 ?*BOUNDb*) )
	      (relevance ?r&:(>= ?r ?*RELEVANCEb*)))
  (not (comparison (type block) (name ?def) (similar-to ?&~other)
		   (similarity ?ss3&:(> ?ss3 ?s3))))
  =>
;  (printout t "Rule: B - " (call ?def toString) " " ?s3 crlf)
  (modify ?fact (renamed-to ?other) (similarity ?s3)))


(defrule renameDN
  ?fact <- (definition (name ?def) (renamed-to unknown))
  (comparison (type definition) (name ?def)
	      (similar-to
	       ?other&:(eq (call ?def getName) (call ?other getName)))
	      (similarity 100))
  (not (comparison (type references) (name ?def)))
  =>
;  (printout t "Rule: DN - " (call ?def toString) crlf)
  (modify ?fact (renamed-to ?other) (similarity 100)))


;;;;;;;;;;;;;;;;;
;;; checkout  ;;;
;;;;;;;;;;;;;;;;;
(defrule checkout-all
  ?fact <- (definition (name ?from) (renamed-to ?to&~unknown&~null)
	     (similarity ?sim))
  =>
;  (printout t "+++ " (?from toString) " -> " (?to  toString) "  sim: " ?sim
;  	    "%" crlf)
  (retract ?fact)
  (call ?*renaming* putInMapping ?from ?to))

