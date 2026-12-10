//go:build darwin

package tunnel

import (
	"bytes"
	"context"
	"os"
	"path/filepath"
	"reflect"
	"sync"
	"testing"
)

func TestNormalizeAgentSessionType(t *testing.T) {
	if got := normalizeAgentSessionType("LoginWindow", 502); got != "LoginWindow" {
		t.Fatalf("explicit LoginWindow = %q, want LoginWindow", got)
	}
	if got := normalizeAgentSessionType("aqua", 0); got != "Aqua" {
		t.Fatalf("explicit Aqua = %q, want Aqua", got)
	}
	if got := normalizeAgentSessionType("", 0); got != "LoginWindow" {
		t.Fatalf("uid 0 fallback = %q, want LoginWindow", got)
	}
	if got := normalizeAgentSessionType("", 502); got != "Aqua" {
		t.Fatalf("uid 502 fallback = %q, want Aqua", got)
	}
}

func TestAgentLogForwarderBuffersAndStreams(t *testing.T) {
	var rawBuf bytes.Buffer
	fwd := newAgentLogForwarder(&rawBuf)
	_, _ = fwd.Write([]byte("[session-agent] boot\r\n[vdd] partial"))
	_, _ = fwd.Write([]byte(" line\n"))

	var mu sync.Mutex
	var got []string
	ctx, cancel := context.WithCancel(context.Background())
	detach := fwd.attach(ctx, 502, "Aqua", func(msg bridgeAgentMsg) error {
		if msg.Type == "log" {
			mu.Lock()
			got = append(got, msg.Line)
			mu.Unlock()
		}
		return nil
	})

	_, _ = fwd.Write([]byte("[session] ScreenCaptureKit started\n"))
	detach()
	cancel()

	want := []string{
		"[session-agent] boot",
		"[vdd] partial line",
		"[session] ScreenCaptureKit started",
	}
	mu.Lock()
	defer mu.Unlock()
	if !reflect.DeepEqual(got, want) {
		t.Fatalf("forwarded lines = %#v, want %#v", got, want)
	}
}

func TestResolveDarwinAquaSessionAgentExePrefersAppBundle(t *testing.T) {
	appMacOS := filepath.Join(t.TempDir(), "BB远控.app", "Contents", "MacOS")
	if err := os.MkdirAll(appMacOS, 0o755); err != nil {
		t.Fatal(err)
	}
	desktopExe := filepath.Join(appMacOS, "ldq-remote")
	svcExe := filepath.Join(appMacOS, "ldq-remote-service")
	if err := os.WriteFile(desktopExe, []byte("desktop"), 0o755); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(svcExe, []byte("service"), 0o755); err != nil {
		t.Fatal(err)
	}

	got := resolveDarwinAquaSessionAgentExe(appMacOS, "/Library/Application Support/ldq-remote/bin/ldq-remote-service")
	if got != desktopExe {
		t.Fatalf("resolveDarwinAquaSessionAgentExe = %q, want %q", got, desktopExe)
	}

	_ = os.Remove(desktopExe)
	gotFallback := resolveDarwinAquaSessionAgentExe(appMacOS, "/Library/Application Support/ldq-remote/bin/ldq-remote-service")
	if gotFallback != svcExe {
		t.Fatalf("resolveDarwinAquaSessionAgentExe without ldq-remote = %q, want %q", gotFallback, svcExe)
	}
}

func TestConsoleAgentHandoffWaitsForMatchingSession(t *testing.T) {
 login := &connectedBridgeAgent{uid: 0, sessionType: "LoginWindow", sessionID: darwinLoginWindowSessionID}
 aqua := &connectedBridgeAgent{uid: 501, sessionType: "Aqua", sessionID: darwinSessionIDForConsoleUID(501)}
 other := &connectedBridgeAgent{uid: 502, sessionType: "Aqua"}
 cases := []struct {
  name string
  agents map[*connectedBridgeAgent]struct{}
  uid uint32
  known bool
  want *connectedBridgeAgent
 }{
  {"boot uses login agent", map[*connectedBridgeAgent]struct{}{login: {}, other: {}}, 0, true, login},
  {"login transition waits for Aqua instead of stale login agent", map[*connectedBridgeAgent]struct{}{login: {}}, 501, true, nil},
  {"wrong user cannot capture current desktop", map[*connectedBridgeAgent]struct{}{login: {}, other: {}}, 501, true, nil},
  {"Aqua ready", map[*connectedBridgeAgent]struct{}{login: {}, aqua: {}, other: {}}, 501, true, aqua},
  {"logout waits for login agent", map[*connectedBridgeAgent]struct{}{aqua: {}}, 0, true, nil},
  {"unknown console retains fallback", map[*connectedBridgeAgent]struct{}{login: {}}, 0, false, login},
 }
 for _, tt := range cases {
  t.Run(tt.name, func(t *testing.T) {
   if got := pickDarwinConsoleAgent(tt.agents, tt.uid, tt.known); got != tt.want { t.Fatal("selected wrong console agent") }
  })
 }
}
