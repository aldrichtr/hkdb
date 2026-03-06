;;; Directory Local Variables            -*- no-byte-compile: t -*-
;;; For more information see (info "(emacs) Directory Variables")


((nil . ((projectile-project-test-cmd . "clj -M:test/run")
         (projectile-project-test-dir . "test/")
         (projectile-project-test-suffix . "_test")
         (projectile-project-compilation-cmd . "clj -T:build uberjar")
         (projectile-project-run-cmd . "java -jar target/hkdb-0.1.0-standalone.jar add --help")))
 (clojure-mode . ((fill-column . 105)
                  (mode . auto-fill)
                  (indent-tabs-mode . nil))))

;;; .dir-locals.el ends here
