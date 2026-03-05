;;; build.clj --- Build runner for hkdb -*- mode: clojure -*-
;;
;; Optimized build script using clojure.tools.build.
;; Provides tasks for cleaning, building JARs, and creating Uberjars.

(ns build
  "Build library for hkdb."
  (:require [clojure.tools.build.api :as b]
            [clojure.pprint :refer [pprint]]
            [clojure.java.io :as io]
            [build-helpers.version :as v]))

;;; Project Configuration
(def project
  "Static project configuration."
  {:lib 'io.github.com/hkdb
   :name "hkdb"
   :desc "Manage Hotkeys across all your applications."
   :url "https://github.com/aldrichtr/hkdb"
   :author "Timothy R Aldrich"
   :version (v/version-string)
   :main "hkdb.core"
   :src-dirs ["src"]
   :resource-dirs ["resources"]
   :class-dir "classes"
   :target "out"})


(defn- class-dir
  "Return the class directory of the project."
  []
  (str (io/file (:target project)(:class-dir project))))

;;; POM Template
(defn- pom-template [version]
  [[:description (:desc project)]
   [:url (:url project)]
   [:licenses
    [:license
     [:name "Eclipse Public License"]
     [:url "http://www.eclipse.org/legal/epl-v10.html"]]]
   [:developers [:developer [:name (:author project)]]]
   [:scm
    [:url (:url project)]
    [:connection (concat"scm:git" (:url project) ".git")]
    ;; [:developerConnection "scm:git:ssh:git@github.com:aldrichtr/hkdb.git"]
    [:tag (str "v" version)]]])

(defn- base-opts
  "Calculates shared build options based on the project configuration."
  [opts]
  (let [opts (merge project opts)]
    (assoc opts
           :jar-file (format "%s/%s-%s.jar" (:target opts) (:name opts) (:version opts))
           :uber-file (format "%s/%s-%s-standalone.jar" (:target opts) (:name opts) (:version opts))
           :basis (b/create-basis opts)
           :pom-data (pom-template (:version opts)))))

;;; Public Tasks

(defn clean
  "Deletes the target directory."
  [& extra]
  (println "Cleaning target directory...")
  (b/delete {:path "target"})
  (when extra
    (println "Cleaning additional directories.")
    (map b/delete extra)))

(defn print-opts
  "Prints the calculated options for debugging/validation."
  [opts]
  (pprint (base-opts opts)))

(defn jar
  "Builds a thin library JAR file."
  [opts]
  (let [opts (base-opts opts)]
    (clean nil)
    (println "Writing pom.xml...")
    (b/write-pom opts)
    (println "Copying sources to" (:class-dir opts) "...")
    (b/copy-dir {:src-dirs (concat (:src-dirs opts) (:resource-dirs opts))
                 :target-dir (:class-dir opts)})
    (println "Building JAR:" (:jar-file opts))
    (b/jar opts))
  opts)

(defn uberjar
  "Creates a standalone Uberjar including all dependencies."
  [opts]
  (let [opts (base-opts opts)]
    (clean nil)
    (println "Copying sources...")
    (b/copy-dir {:src-dirs (concat (:src-dirs opts) (:resource-dirs opts))
                 :target-dir (:class-dir opts)})
    (println "Compiling Clojure sources...")
    (b/compile-clj opts)
    (println "Creating Uberjar:" (:uber-file opts))
    (b/uber opts))
  opts)

