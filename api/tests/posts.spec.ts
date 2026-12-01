import { test, expect } from "../src/fixtures";
import { commentSchema, newPostSchema, postSchema } from "../src/schemas/post";
import { z } from "zod";

// JSONPlaceholder is a mock API: writes return realistic responses but are not
// persisted, so these tests assert the response contract, not stored state.

test.describe("GET /posts", () => {
  test("returns the post collection matching the schema", async ({ posts }) => {
    const res = await posts.list();
    expect(res.status()).toBe(200);
    expect(res.headers()["content-type"]).toContain("application/json");
    const body = z.array(postSchema).parse(await res.json());
    expect(body.length).toBeGreaterThan(0);
  });

  test("filters by userId", async ({ posts }) => {
    const res = await posts.list({ userId: 1 });
    expect(res.status()).toBe(200);
    const body = z.array(postSchema).parse(await res.json());
    expect(body.length).toBeGreaterThan(0);
    for (const post of body) expect(post.userId).toBe(1);
  });

  test("returns an empty list for an unknown userId", async ({ posts }) => {
    const res = await posts.list({ userId: 999999 });
    expect(res.status()).toBe(200);
    expect(await res.json()).toEqual([]);
  });
});

test.describe("GET /posts/:id", () => {
  test("returns a single post matching the schema", async ({ posts }) => {
    const res = await posts.get(1);
    expect(res.status()).toBe(200);
    const post = postSchema.parse(await res.json());
    expect(post.id).toBe(1);
  });

  test("returns 404 for a post that does not exist", async ({ posts }) => {
    const res = await posts.get(999999);
    expect(res.status()).toBe(404);
  });

  test("returns 404 for a non-numeric id", async ({ posts }) => {
    const res = await posts.get("not-a-number");
    expect(res.status()).toBe(404);
  });

  test("returns the comments for a post", async ({ posts }) => {
    const res = await posts.comments(1);
    expect(res.status()).toBe(200);
    const comments = z.array(commentSchema).parse(await res.json());
    expect(comments.length).toBeGreaterThan(0);
    for (const comment of comments) expect(comment.postId).toBe(1);
  });
});

test.describe("write operations (mocked by the API)", () => {
  const payload = newPostSchema.parse({
    userId: 1,
    title: "Automation showcase post",
    body: "Created by the Playwright API suite.",
  });

  test("POST /posts echoes the payload and assigns an id", async ({ posts }) => {
    const res = await posts.create(payload);
    expect(res.status()).toBe(201);
    const created = postSchema.parse(await res.json());
    expect(created).toMatchObject(payload);
  });

  test("PUT /posts/:id returns the updated resource", async ({ posts }) => {
    const res = await posts.update(1, payload);
    expect(res.status()).toBe(200);
    expect(await res.json()).toMatchObject({ id: 1, ...payload });
  });

  test("PATCH /posts/:id applies a partial update", async ({ posts }) => {
    const res = await posts.patch(1, { title: "Patched title" });
    expect(res.status()).toBe(200);
    expect(await res.json()).toMatchObject({ id: 1, title: "Patched title" });
  });

  test("DELETE /posts/:id succeeds", async ({ posts }) => {
    const res = await posts.remove(1);
    expect(res.status()).toBe(200);
  });

  test("the schema rejects a payload missing required fields", () => {
    const result = newPostSchema.safeParse({ userId: 1, title: "" });
    expect(result.success).toBe(false);
  });
});

test.describe("negative routes", () => {
  test("unknown resource returns 404", async ({ request }) => {
    const res = await request.get("/does-not-exist");
    expect(res.status()).toBe(404);
  });
});
