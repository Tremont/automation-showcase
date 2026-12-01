import type { APIRequestContext, APIResponse } from "@playwright/test";
import type { NewPost } from "../schemas/post";

// Thin typed client: returns raw responses so tests decide what to assert
// (status, headers, body shape) for both positive and negative cases.
export class PostsClient {
  constructor(private readonly request: APIRequestContext) {}

  list(query?: Record<string, string | number>): Promise<APIResponse> {
    return this.request.get("/posts", { params: query });
  }

  get(id: number | string): Promise<APIResponse> {
    return this.request.get(`/posts/${id}`);
  }

  comments(postId: number | string): Promise<APIResponse> {
    return this.request.get(`/posts/${postId}/comments`);
  }

  create(post: NewPost): Promise<APIResponse> {
    return this.request.post("/posts", { data: post });
  }

  update(id: number, post: NewPost): Promise<APIResponse> {
    return this.request.put(`/posts/${id}`, { data: post });
  }

  patch(id: number, fields: Partial<NewPost>): Promise<APIResponse> {
    return this.request.patch(`/posts/${id}`, { data: fields });
  }

  remove(id: number): Promise<APIResponse> {
    return this.request.delete(`/posts/${id}`);
  }
}
