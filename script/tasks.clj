(ns tasks
  (:require [babashka.fs :as fs]
            [babashka.http-client :as http]
            [clojure.edn :as edn]
            [clojure.string :as str])
  (:import [java.time Year]))

(defn- parse-args [opts]
  (let [year (get opts :y (.getValue (Year/now)))
        day (get opts :d 1)]
    {:year (if (string? year) (parse-long year) year)
     :day  (if (string? day) (parse-long day) day)}))

(defn- input-file [year day]
  ;; Existing 2025 solutions read from the original flat data directory.
  (if (= year 2025)
    (format "data/d%s.txt" day)
    (format "data/y%s/d%s.txt" year day)))

(defn- read-session-token []
  (let [env-file "env.edn"]
    (if (fs/exists? env-file)
      (:session-token (edn/read-string (slurp env-file)))
      (throw (ex-info "env.edn not found! Create it with {:session-token \"your-token\"}" {})))))

(defn download [opts]
  (let [{:keys [year day]} (parse-args opts)
        filename (input-file year day)]
    (if (fs/exists? filename)
      (println (format "⚠️  Input already exists: %s" filename))
      (let [url (format "https://adventofcode.com/%s/day/%s/input" year day)
            session-token (read-session-token)]
        (println (format "📥 Downloading input for %s day %s..." year day))
        (let [{:keys [status body]} (http/get url {:headers {"Cookie" (str "session=" session-token)}})]
          (when-not (= 200 status)
            (throw (ex-info (format "Failed to download (status %s)" status) {:status status})))
          (fs/create-dirs (fs/parent filename))
          (spit filename body)
          (println (format "✅ Saved to %s" filename)))))))

(defn template [opts]
  (let [{:keys [year day]} (parse-args opts)
        dir (str "src/y" year)
        filename (str dir "/d" day ".clj")
        input-path (input-file year day)]
    (if (fs/exists? filename)
      (println (format "⚠️  Template already exists: %s" filename))
      (let [template-str (format "(ns y%s.d%s
  (:require [clojure.string :as str]))

(def input (slurp \"%s\"))

(defn parse [s]
  (->> (str/split-lines s)
       ;; parse here
       ))

(def data (parse input))
" year day input-path)]
        (println (format "📝 Creating template for %s day %s..." year day))
        (fs/create-dirs dir)
        (spit filename template-str)
        (println (format "✅ Created %s" filename))))))

;; --- Setup (download + template) ---

(defn setup [opts]
  (let [{:keys [year day]} (parse-args opts)
        day-opts {:y year :d day}]
    (download day-opts)
    (template day-opts)
    (println "\n🎄 Ready to solve! Start REPL with: bb repl")))
