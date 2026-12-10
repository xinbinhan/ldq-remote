package tunnel

import (
 "path/filepath"
 "testing"
)

func TestPreloginCapturePrefersBundleAndRetainsSystemFallback(t *testing.T) {
 app := filepath.Join(t.TempDir(), "BB远控.app", "Contents", "MacOS")
 system := filepath.Join(t.TempDir(), "system-bin")
 got := darwinPreloginStreamerCandidates(app, system)
 wantFirst := filepath.Join(filepath.Dir(app), "Helpers", "ldq-remote-streamer")
 if len(got) < 2 || got[0] != wantFirst { t.Fatalf("first candidate = %v, want bundle helper %q", got, wantFirst) }
 wantLast := filepath.Join(system, "ldq-remote-streamer")
 if got[len(got)-1] != wantLast { t.Fatalf("missing final system fallback: %v", got) }
 empty := darwinPreloginStreamerCandidates("", system)
 for _, path := range empty { if path == "ldq-remote-streamer" { t.Fatal("must not resolve helpers relative to working directory") } }
}
